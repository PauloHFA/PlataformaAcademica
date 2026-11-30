import { Component, DestroyRef, Inject, OnInit, PLATFORM_ID, inject } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { CommonModule, isPlatformBrowser } from '@angular/common';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { catchError } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { UsuarioService } from '../../services/usuario.service';
import { AuthService } from '../../services/auth.service';
import { LoginResponse } from '../../models/usuario.model';

/**
 * Componente de Login da plataforma.
 * Autentica via JWT e delega a persistência de sessão ao AuthService.
 */
@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})
export class LoginComponent implements OnInit {
  formulario!: FormGroup;
  carregando = false;
  mensagemErro = '';
  mensagemSucesso = '';
  usuarioLogado: LoginResponse | null = null;

  private readonly destroyRef = inject(DestroyRef);

  constructor(
    private formBuilder: FormBuilder,
    private usuarioService: UsuarioService,
    private authService: AuthService,
    private router: Router,
    private route: ActivatedRoute,
    @Inject(PLATFORM_ID) private platformId: object
  ) { }

  ngOnInit(): void {
    this.inicializarFormulario();
    this.processarRetornoDeAutenticacao();
  }

  private inicializarFormulario(): void {
    this.formulario = this.formBuilder.group({
      email: ['', [Validators.required, Validators.email]],
      senha: ['', [Validators.required, Validators.minLength(6)]]
    });
  }

  fazerLogin(): void {
    if (this.formulario.invalid) {
      this.mensagemErro = 'Por favor, preencha todos os campos corretamente';
      return;
    }

    this.carregando = true;
    this.mensagemErro = '';

    const { email, senha } = this.formulario.value;

    // Tenta login como professor primeiro; se falhar, tenta como usuário padrão
    this.usuarioService.loginProfessor(email, senha).pipe(
      catchError(() => this.usuarioService.login(email, senha)),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe({
      next: (resposta: LoginResponse) => {
        this.salvarUsuarioENavegar(resposta);
      },
      error: (erro) => {
        this.mensagemErro = erro.message || 'Email ou senha incorretos';
        this.carregando = false;
      }
    });
  }

  get email() {
    return this.formulario.get('email');
  }

  get senha() {
    return this.formulario.get('senha');
  }

  loginComGoogle(): void {
    this.iniciarLoginSocial('google');
  }

  loginComFacebook(): void {
    this.iniciarLoginSocial('facebook');
  }

  private iniciarLoginSocial(provedor: 'google' | 'facebook'): void {
    if (!isPlatformBrowser(this.platformId)) {
      return;
    }
    const backendOrigin = environment.apiUrl.replace(/\/api\/?$/, '');
    window.location.assign(`${backendOrigin}/oauth2/authorization/${provedor}`);
  }

  private processarRetornoDeAutenticacao(): void {
    this.route.queryParamMap
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(params => {
        if (params.get('confirmado') === 'true') {
          this.mensagemSucesso = 'E-mail confirmado. Você já pode entrar na plataforma.';
        } else if (params.get('confirmado') === 'false') {
          this.mensagemErro = 'O link de confirmação é inválido ou expirou.';
        }

        const oauthStatus = params.get('oauth');
        if (oauthStatus === 'sucesso') {
          const code = params.get('code');
          if (code && isPlatformBrowser(this.platformId)) {
            this.carregando = true;
            this.authService.trocarCodigoOAuth2(code)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe({
                next: (resposta) => {
                  this.usuarioLogado = resposta;
                  this.carregando = false;
                  this.router.navigate(['/feed'], { replaceUrl: true });
                },
                error: () => {
                  this.carregando = false;
                  this.mensagemErro = 'Código de login social inválido ou expirado.';
                }
              });
          } else {
            this.mensagemErro = 'Retorno de login social inválido.';
          }
        } else if (oauthStatus === 'erro') {
          this.mensagemErro = 'Não foi possível concluir o login social.';
        }
      });
  }

  private salvarUsuarioENavegar(resposta: LoginResponse): void {
    this.usuarioLogado = resposta;
    this.authService.salvarSessao(resposta);
    this.carregando = false;

    const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl');
    const safeReturnUrl = returnUrl && returnUrl.startsWith('/') && !returnUrl.startsWith('//')
      ? returnUrl
      : '/feed';
    this.router.navigateByUrl(safeReturnUrl);
  }
}
