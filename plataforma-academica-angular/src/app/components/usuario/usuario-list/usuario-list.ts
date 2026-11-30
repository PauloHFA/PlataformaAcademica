import { Component, Inject, OnDestroy, OnInit, PLATFORM_ID } from '@angular/core';
import { CommonModule, isPlatformBrowser } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { UsuarioService } from '../../../services/usuario.service';
import { AmizadeService } from '../../../services/amizade.service';
import { AuthService } from '../../../services/auth.service';
import { Usuario } from '../../../models/usuario.model';

@Component({
  selector: 'app-usuario-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './usuario-list.html',
  styleUrl: './usuario-list.css'
})
export class UsuarioListComponent implements OnInit, OnDestroy {
  usuarios: Usuario[] = [];
  carregando = false;
  mensagemErro = '';
  currentUserId: string | null = null;
  amigosIds: Set<string> = new Set();
  pendentesIds: Set<string> = new Set();
  termoBusca = '';
  filtroPerfil = 'todos';
  private readonly destroy$ = new Subject<void>();

  constructor(
    private usuarioService: UsuarioService,
    private amizadeService: AmizadeService,
    private authService: AuthService,
    @Inject(PLATFORM_ID) private platformId: object
  ) { }

  ngOnInit(): void {
    if (isPlatformBrowser(this.platformId)) {
      this.currentUserId = this.authService.getUsuarioId();
    }
    this.carregarDados();
  }

  carregarDados(): void {
    if (!this.currentUserId) return;

    this.carregarUsuarios();
    this.carregarAmigos();
    this.carregarPendentes();
  }

  listarUsuarios(): void {
    this.carregarDados();
  }

  carregarUsuarios(): void {
    this.carregando = true;
    this.mensagemErro = '';
    this.usuarios = [];

    this.usuarioService.listarUsuarios()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (data: Usuario[]) => {
          this.usuarios = data || [];
          this.carregando = false;
        },
        error: (err: Error) => {
          this.mensagemErro = err.message || 'Erro ao carregar a lista de usuários. Tente novamente mais tarde.';
          this.carregando = false;
          this.usuarios = [];
        }
      });
  }

  carregarAmigos(): void {
    if (!this.currentUserId) return;

    this.amizadeService.listarAmigos(this.currentUserId)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (amigos) => {
          this.amigosIds.clear();
          amigos.forEach(a => {
            if (String(a.solicitanteId) === this.currentUserId) {
              this.amigosIds.add(String(a.destinatarioId));
            } else {
              this.amigosIds.add(String(a.solicitanteId));
            }
          });
        },
        error: () => { }
      });
  }

  carregarPendentes(): void {
    if (!this.currentUserId) return;

    this.amizadeService.listarPendentes(this.currentUserId)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (pendentes) => {
          this.pendentesIds.clear();
          pendentes.forEach(p => {
            if (String(p.solicitanteId) === this.currentUserId) {
              this.pendentesIds.add(String(p.destinatarioId));
            } else {
              this.pendentesIds.add(String(p.solicitanteId));
            }
          });
        },
        error: () => { }
      });
  }

  temRelacao(usuarioId: string | number): boolean {
    const key = String(usuarioId);
    return this.amigosIds.has(key) || this.pendentesIds.has(key);
  }

  getStatusBotao(usuarioId: string | number): string {
    const key = String(usuarioId);
    if (this.amigosIds.has(key)) return 'Amigo';
    if (this.pendentesIds.has(key)) return 'Pendente';
    return 'Adicionar';
  }

  get usuariosFiltrados(): Usuario[] {
    const termo = this.termoBusca.trim().toLowerCase();

    return this.usuarios.filter(usuario => {
      const nome = `${usuario.nome || ''} ${usuario.sobrenome || ''}`.toLowerCase();
      const email = (usuario.email || '').toLowerCase();
      const perfil = this.getPerfil(usuario).toLowerCase();
      const correspondeBusca = !termo || nome.includes(termo) || email.includes(termo);
      const correspondePerfil = this.filtroPerfil === 'todos' || perfil === this.filtroPerfil;
      return correspondeBusca && correspondePerfil;
    });
  }

  get totalUtilizadores(): number {
    return this.usuarios.length;
  }

  get totalProfessores(): number {
    return this.usuarios.filter(usuario => this.getPerfil(usuario) === 'professor').length;
  }

  get totalAlunos(): number {
    return this.usuarios.filter(usuario => this.getPerfil(usuario) === 'aluno').length;
  }

  getPerfil(usuario: Usuario): string {
    const perfil = (usuario.tipoUsuario || '').toLowerCase();
    return perfil.includes('prof') || Boolean(usuario.matricula) ? 'professor' : 'aluno';
  }

  getNomeCompleto(usuario: Usuario): string {
    return `${usuario.nome || ''} ${usuario.sobrenome || ''}`.trim() || 'Utilizador';
  }

  getInicial(usuario: Usuario): string {
    return this.getNomeCompleto(usuario).charAt(0).toUpperCase();
  }

  trackByUsuarioId(index: number, usuario: Usuario): string | number {
    return usuario.id ?? index;
  }

  solicitarAmizade(amigoId: string | number): void {
    if (!this.currentUserId) {
      alert('Você precisa estar logado');
      return;
    }

    if (this.temRelacao(amigoId)) {
      alert('Você já tem uma relação com este usuário');
      return;
    }

    this.amizadeService.enviarSolicitacao(this.currentUserId, amigoId)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: () => {
          alert('Solicitação de amizade enviada!');
          this.pendentesIds.add(String(amigoId));
        },
        error: (err) => {
          const mensagem = err.error?.error || err.error?.message || 'Erro ao enviar solicitação';
          alert(mensagem);
        }
      });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }
}
