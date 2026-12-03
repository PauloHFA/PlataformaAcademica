import { Component, Inject, OnDestroy, OnInit, PLATFORM_ID } from '@angular/core';
import { CommonModule, isPlatformBrowser } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Subject, forkJoin, of } from 'rxjs';
import { catchError, takeUntil } from 'rxjs/operators';
import { AmizadeService } from '../../services/amizade.service';
import { UsuarioService } from '../../services/usuario.service';
import { AuthService } from '../../services/auth.service';
import { ToastService } from '../../services/toast.service';
import { Amizade } from '../../models/amizade.model';
import { Usuario } from '../../models/usuario.model';

@Component({
  selector: 'app-amigos',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './amigos.component.html',
  styleUrl: './amigos.component.css'
})
export class AmigosComponent implements OnInit, OnDestroy {
  currentUserId: string | null = null;
  amigos: Amizade[] = [];
  pendentes: Amizade[] = [];
  usuarios: Usuario[] = [];
  usuariosFiltrados: Usuario[] = [];
  busca = '';
  carregando = true;
  abaAtiva: 'amigos' | 'pendentes' | 'adicionar' = 'amigos';

  private readonly destroy$ = new Subject<void>();

  constructor(
    private amizadeService: AmizadeService,
    private usuarioService: UsuarioService,
    private authService: AuthService,
    private toast: ToastService,
    private router: Router,
    @Inject(PLATFORM_ID) private platformId: object
  ) { }

  ngOnInit(): void {
    if (!isPlatformBrowser(this.platformId)) {
      this.carregando = false;
      return;
    }
    this.currentUserId = this.authService.getUsuarioId();
    if (this.currentUserId) {
      this.carregarDados();
    } else {
      this.carregando = false;
    }
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  carregarDados(carregarUsuariosDepois = false): void {
    if (!this.currentUserId) return;

    this.carregando = true;
    forkJoin({
      amigos: this.amizadeService.listarAmigos(this.currentUserId).pipe(catchError(() => of([] as Amizade[]))),
      pendentes: this.amizadeService.listarPendentes(this.currentUserId).pipe(catchError(() => of([] as Amizade[])))
    })
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: ({ amigos, pendentes }) => {
          this.amigos = amigos;
          this.pendentes = pendentes;
          this.carregando = false;
          if (carregarUsuariosDepois) {
            this.carregarUsuarios();
          }
        },
        error: () => {
          this.carregando = false;
        }
      });
  }

  carregarUsuarios(): void {
    this.usuarioService.listarUsuarios()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (usuarios) => {
          this.usuarios = usuarios.filter(u => {
            if (u.id === this.currentUserId) return false;
            return !this.jaTemRelacao(u.id!);
          });
          this.filtrarUsuarios();
        },
        error: () => { }
      });
  }

  jaTemRelacao(usuarioId: string): boolean {
    const jaAmigo = this.amigos.some(a =>
      a.solicitanteId === usuarioId || a.destinatarioId === usuarioId
    );
    const jaPendente = this.pendentes.some(p =>
      p.solicitanteId === usuarioId || p.destinatarioId === usuarioId
    );
    return jaAmigo || jaPendente;
  }

  filtrarUsuarios(): void {
    const termo = this.busca.toLowerCase().trim();
    if (!termo) {
      this.usuariosFiltrados = this.usuarios;
    } else {
      this.usuariosFiltrados = this.usuarios.filter(u =>
        u.nome?.toLowerCase().includes(termo) ||
        u.email?.toLowerCase().includes(termo)
      );
    }
  }

  mudarAba(aba: 'amigos' | 'pendentes' | 'adicionar'): void {
    this.abaAtiva = aba;
    if (aba === 'adicionar') {
      this.carregarDados(true);
    }
  }

  irParaUsuarios(): void {
    this.router.navigate(['/usuarios']);
  }

  enviarSolicitacao(destinatarioId: string): void {
    if (!this.currentUserId) return;

    this.amizadeService.enviarSolicitacao(this.currentUserId, destinatarioId)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: () => {
          this.toast.success('Solicitação enviada!');
          this.carregarDados(true);
        },
        error: (err) => {
          const mensagem = err.error?.error || err.error?.message || 'Erro ao enviar solicitação';
          this.toast.error(mensagem);
        }
      });
  }

  responder(id: string | number, acao: 'aceitar' | 'recusar'): void {
    this.amizadeService.responderSolicitacao(id, acao)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: () => {
          this.toast.success(acao === 'aceitar' ? 'Solicitação aceita!' : 'Solicitação recusada');
          this.carregarDados(this.usuarios.length > 0);
        },
        error: () => {
          this.toast.error('Erro ao responder solicitação');
        }
      });
  }

  remover(id: string | number): void {
    if (!confirm('Deseja remover esta amizade?')) return;

    this.amizadeService.removerAmizade(id)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: () => {
          this.toast.success('Amizade removida');
          this.carregarDados(this.usuarios.length > 0);
        },
        error: () => {
          this.toast.error('Erro ao remover amizade');
        }
      });
  }

  trackById(index: number, item: { id?: string | number }): string | number {
    return item.id ?? index;
  }

  getAmigoNome(amizade: Amizade): string {
    return amizade.solicitanteId === this.currentUserId
      ? amizade.destinatarioNome || 'Usuário'
      : amizade.solicitanteNome || 'Usuário';
  }

  isRecebida(amizade: Amizade): boolean {
    return amizade.destinatarioId === this.currentUserId;
  }
}
