import { Component, OnInit, OnDestroy, PLATFORM_ID, Inject } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { CommonModule, isPlatformBrowser } from '@angular/common';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { PerfilService } from '../../services/perfil.service';
import { AuthService } from '../../services/auth.service';
import { Perfil, PerfilDTO } from '../../models/perfil.model';

/**
 * Componente para criar/editar o perfil de um usuário (SSR-safe e compatível com UUID).
 */
@Component({
  selector: 'app-perfil-editar',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  templateUrl: './perfil-editar.component.html',
  styleUrl: './perfil-editar.component.css'
})
export class PerfilEditarComponent implements OnInit, OnDestroy {
  formulario!: FormGroup;
  carregando = true;
  carregandoSalvar = false;
  mensagemErro = '';
  mensagemSucesso = '';
  modo: 'criar' | 'editar' = 'criar';
  usuarioLogado: Record<string, any> | null = null;
  perfilId?: string | number;
  previewFoto: string | null = null;
  private readonly destroy$ = new Subject<void>();
  private redirectTimer?: ReturnType<typeof setTimeout>;

  constructor(
    private formBuilder: FormBuilder,
    private perfilService: PerfilService,
    private authService: AuthService,
    private route: ActivatedRoute,
    private router: Router,
    @Inject(PLATFORM_ID) private platformId: object
  ) { }

  ngOnInit(): void {
    this.inicializarFormulario();

    if (!isPlatformBrowser(this.platformId)) {
      this.carregando = false;
      return;
    }

    const usuarioId = this.authService.getUsuarioId();
    const usuarioData = this.authService.getUsuario();

    if (!usuarioId) {
      this.mensagemErro = 'Você precisa estar logado';
      this.carregando = false;
      return;
    }

    this.usuarioLogado = { ...(usuarioData || {}), id: usuarioId };
    this.carregarEstadoInicial();
  }

  private carregarEstadoInicial(): void {
    const queryId = this.route.snapshot.queryParamMap.get('id');
    if (queryId) {
      this.perfilId = queryId;
      this.modo = 'editar';
      this.carregarPerfil();
      return;
    }

    this.perfilService.buscarPorUsuarioId(this.usuarioLogado!['id'])
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (perfil: Perfil) => {
          // Perfil já existe: entra direto em modo edição sem redirecionar para rota quebrada
          this.perfilId = perfil.id ?? this.usuarioLogado!['id'];
          this.modo = 'editar';
          this.preencherFormularioComPerfil(perfil);
          this.carregando = false;
        },
        error: () => {
          this.modo = 'criar';
          this.preencherDadosUsuario();
          this.carregando = false;
        }
      });
  }

  private inicializarFormulario(): void {
    this.formulario = this.formBuilder.group({
      nome: ['', Validators.required],
      sobrenome: [''],
      email: ['', [Validators.required, Validators.email]],
      instituicaoEnsino: [''],
      cep: [''],
      pais: [''],
      cidade: [''],
      site: [''],
      telefone: [''],
      dataNascimento: [''],
      descricao: [''],
      avatar: [''],
      bio: ['', [Validators.required, Validators.minLength(10)]],
      curso: ['', Validators.required],
      fotoPerfil: ['']
    });
  }

  private preencherDadosUsuario(): void {
    if (!this.usuarioLogado) return;
    this.formulario.patchValue({
      nome: this.usuarioLogado['nome'] || '',
      sobrenome: this.usuarioLogado['sobrenome'] || '',
      email: this.usuarioLogado['email'] || '',
      instituicaoEnsino: this.usuarioLogado['instituicaoEnsino'] || '',
      cep: this.usuarioLogado['cep'] || '',
      pais: this.usuarioLogado['pais'] || '',
      cidade: this.usuarioLogado['cidade'] || '',
      site: this.usuarioLogado['site'] || '',
      telefone: this.usuarioLogado['telefone'] || '',
      dataNascimento: this.usuarioLogado['dataNascimento'] || '',
      descricao: this.usuarioLogado['descricao'] || '',
      avatar: this.usuarioLogado['avatarBase64'] || this.usuarioLogado['avatarUrl'] || ''
    });
    this.formulario.get('email')?.disable();
  }

  private preencherFormularioComPerfil(perfil: Perfil): void {
    this.formulario.patchValue({
      nome: perfil.nome || '',
      sobrenome: perfil.sobrenome || '',
      email: perfil.email || '',
      instituicaoEnsino: perfil.instituicaoEnsino || '',
      cep: perfil.cep || '',
      pais: perfil.pais || '',
      cidade: perfil.cidade || '',
      site: perfil.site || '',
      telefone: perfil.telefone || '',
      dataNascimento: perfil.dataNascimento || '',
      descricao: perfil.descricao || '',
      avatar: perfil.avatarUrl || perfil.avatarBase64 || '',
      bio: perfil.bio || '',
      curso: perfil.curso || '',
      fotoPerfil: perfil.fotoPerfil || ''
    });
    if (perfil.fotoPerfil) {
      this.previewFoto = perfil.fotoPerfil.startsWith('data:') || perfil.fotoPerfil.startsWith('http')
        ? perfil.fotoPerfil
        : `data:image/png;base64,${perfil.fotoPerfil}`;
    }
    this.formulario.get('email')?.disable();
  }

  private carregarPerfil(): void {
    if (!this.perfilId) return;

    this.perfilService.buscarPorId(this.perfilId)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (perfil: Perfil) => {
          this.preencherFormularioComPerfil(perfil);
          this.carregando = false;
        },
        error: () => {
          this.mensagemErro = 'Erro ao carregar perfil para edição';
          this.carregando = false;
        }
      });
  }

  salvarPerfil(): void {
    if (this.formulario.invalid || !this.usuarioLogado) {
      this.mensagemErro = 'Por favor, preencha todos os campos obrigatórios corretamente';
      return;
    }

    this.carregandoSalvar = true;
    this.mensagemErro = '';
    this.mensagemSucesso = '';

    const dto: PerfilDTO = {
      ...(this.modo === 'editar' && { id: this.perfilId }),
      usuarioId: this.usuarioLogado['id'],
      nome: this.formulario.get('nome')?.value || undefined,
      sobrenome: this.formulario.get('sobrenome')?.value || undefined,
      email: this.formulario.get('email')?.value || undefined,
      instituicaoEnsino: this.formulario.get('instituicaoEnsino')?.value || undefined,
      cep: this.formulario.get('cep')?.value || undefined,
      pais: this.formulario.get('pais')?.value || undefined,
      cidade: this.formulario.get('cidade')?.value || undefined,
      site: this.formulario.get('site')?.value || undefined,
      telefone: this.formulario.get('telefone')?.value || undefined,
      dataNascimento: this.formulario.get('dataNascimento')?.value || undefined,
      descricao: this.formulario.get('descricao')?.value || undefined,
      avatar: this.formulario.get('avatar')?.value || undefined,
      bio: this.formulario.get('bio')?.value,
      curso: this.formulario.get('curso')?.value,
      fotoPerfil: this.formulario.get('fotoPerfil')?.value || undefined
    };

    const operacao$ = this.modo === 'criar'
      ? this.perfilService.criar(dto)
      : this.perfilService.atualizar(dto);

    operacao$
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: () => {
          this.mensagemSucesso = `Perfil ${this.modo === 'criar' ? 'criado' : 'atualizado'} com sucesso!`;
          this.carregandoSalvar = false;

          this.redirectTimer = setTimeout(() => {
            this.router.navigate(['/perfil']);
          }, 1500);
        },
        error: (err: Error) => {
          this.mensagemErro = err.message || `Erro ao ${this.modo === 'criar' ? 'criar' : 'atualizar'} perfil`;
          this.carregandoSalvar = false;
        }
      });
  }

  onFotoSelecionada(event: Event): void {
    const input = event.target as HTMLInputElement | null;
    const arquivo = input?.files?.[0];
    if (arquivo) {
      const leitor = new FileReader();
      leitor.onload = () => {
        const result = typeof leitor.result === 'string' ? leitor.result : null;
        if (result) {
          this.previewFoto = result;
          this.formulario.patchValue({ fotoPerfil: result });
        }
      };
      leitor.readAsDataURL(arquivo);
    }
  }

  get nome() {
    return this.formulario.get('nome');
  }

  get email() {
    return this.formulario.get('email');
  }

  get bio() {
    return this.formulario.get('bio');
  }

  get curso() {
    return this.formulario.get('curso');
  }

  ngOnDestroy(): void {
    if (this.redirectTimer) {
      clearTimeout(this.redirectTimer);
    }
    this.destroy$.next();
    this.destroy$.complete();
  }
}
