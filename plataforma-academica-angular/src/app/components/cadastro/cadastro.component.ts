import { Component, DestroyRef, Inject, OnDestroy, OnInit, PLATFORM_ID, inject } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule, AbstractControl } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { CommonModule, isPlatformBrowser } from '@angular/common';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { environment } from '../../../environments/environment';
import { UsuarioService } from '../../services/usuario.service';
import { Usuario } from '../../models/usuario.model';

function senhasIguaisValidator(control: AbstractControl): { [key: string]: boolean } | null {
  const senha = control.get('senha');
  const confirmarSenha = control.get('confirmarSenha');

  if (!senha || !confirmarSenha) {
    return null;
  }

  return senha.value === confirmarSenha.value ? null : { senhasNaoIguais: true };
}

@Component({
  selector: 'app-cadastro',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  templateUrl: './cadastro.component.html',
  styleUrl: './cadastro.component.css'
})
export class CadastroComponent implements OnInit, OnDestroy {
  formulario!: FormGroup;
  formularioEtapa2!: FormGroup;
  carregando = false;
  mensagemErro = '';
  mensagemSucesso = '';
  usuarioCadastrado: Usuario | null = null;
  etapaAtual = 1;
  dadosEtapa1: Record<string, any> | null = null;

  private redirectTimer?: ReturnType<typeof setTimeout>;
  private readonly destroyRef = inject(DestroyRef);

  constructor(
    private formBuilder: FormBuilder,
    private usuarioService: UsuarioService,
    private router: Router,
    @Inject(PLATFORM_ID) private platformId: object
  ) { }

  ngOnInit(): void {
    this.inicializarFormulario();
    this.inicializarFormularioEtapa2();
  }

  ngOnDestroy(): void {
    if (this.redirectTimer) {
      clearTimeout(this.redirectTimer);
    }
  }

  private inicializarFormulario(): void {
    this.formulario = this.formBuilder.group({
      nome: ['', [Validators.required, Validators.minLength(3)]],
      email: ['', [Validators.required, Validators.email]],
      senha: ['', [Validators.required, Validators.minLength(6)]],
      confirmarSenha: ['', Validators.required],
      tipoUsuario: ['normal', Validators.required],
      matricula: ['']
    }, { validators: senhasIguaisValidator });

    this.formulario.get('tipoUsuario')?.valueChanges
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(tipo => {
        const matriculaControl = this.formulario.get('matricula');
        if (tipo === 'professor') {
          matriculaControl?.setValidators([Validators.required, Validators.minLength(8), Validators.maxLength(8)]);
        } else {
          matriculaControl?.clearValidators();
        }
        matriculaControl?.updateValueAndValidity();
      });
  }

  private inicializarFormularioEtapa2(): void {
    this.formularioEtapa2 = this.formBuilder.group({
      sobrenome: ['', Validators.required],
      dataNascimento: ['', Validators.required],
      telefone: ['', Validators.required],
      instituicaoEnsino: ['', Validators.required],
      cep: ['', Validators.required],
      pais: ['', Validators.required],
      cidade: ['', Validators.required],
      descricao: [''],
      site: ['']
    });
  }

  avancarParaEtapa2(): void {
    if (this.formulario.invalid) {
      this.mensagemErro = 'Por favor, preencha todos os campos corretamente';
      return;
    }
    this.dadosEtapa1 = this.formulario.value;
    this.etapaAtual = 2;
    this.mensagemErro = '';
  }

  voltarParaEtapa1(): void {
    this.etapaAtual = 1;
    this.mensagemErro = '';
  }

  cadastrar(): void {
    if (this.formularioEtapa2.invalid || !this.dadosEtapa1) {
      this.mensagemErro = 'Por favor, preencha todos os campos obrigatórios';
      return;
    }

    this.carregando = true;
    this.mensagemErro = '';
    this.mensagemSucesso = '';

    const dadosCompletos: Record<string, any> = {
      ...this.dadosEtapa1,
      ...this.formularioEtapa2.value
    };
    delete dadosCompletos['confirmarSenha'];
    const tipoUsuario = dadosCompletos['tipoUsuario'];
    delete dadosCompletos['tipoUsuario'];

    const endpoint = tipoUsuario === 'professor' ? 'professores' : 'usuarios';

    this.usuarioService.cadastrarUsuario(dadosCompletos as Usuario, endpoint)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (usuarioCadastrado: Usuario) => {
          this.usuarioCadastrado = usuarioCadastrado;
          this.mensagemSucesso = 'Cadastro realizado com sucesso! Redirecionando para login...';
          this.redirectTimer = setTimeout(() => {
            this.router.navigate(['/login']);
          }, 2000);
        },
        error: (erro) => {
          this.mensagemErro = erro.message || 'Erro ao realizar cadastro. Email pode já estar em uso.';
          this.carregando = false;
        }
      });
  }

  get nome() {
    return this.formulario.get('nome');
  }

  get email() {
    return this.formulario.get('email');
  }

  get senha() {
    return this.formulario.get('senha');
  }

  get confirmarSenha() {
    return this.formulario.get('confirmarSenha');
  }

  get senhasNaoIguais() {
    return this.formulario.hasError('senhasNaoIguais');
  }

  get tipoUsuario() {
    return this.formulario.get('tipoUsuario');
  }

  get matricula() {
    return this.formulario.get('matricula');
  }

  cadastroComGoogle(): void {
    this.iniciarCadastroSocial('google');
  }

  cadastroComFacebook(): void {
    this.iniciarCadastroSocial('facebook');
  }

  private iniciarCadastroSocial(provedor: 'google' | 'facebook'): void {
    if (isPlatformBrowser(this.platformId)) {
      const backendOrigin = environment.apiUrl.replace(/\/api\/?$/, '');
      window.location.assign(`${backendOrigin}/oauth2/authorization/${provedor}`);
    }
  }
}
