import { Component, Inject, OnDestroy, OnInit, PLATFORM_ID } from '@angular/core';
import { CommonModule, isPlatformBrowser } from '@angular/common';
import { Subject, interval, of } from 'rxjs';
import { catchError, switchMap, takeUntil } from 'rxjs/operators';
import { AmizadeService } from '../../services/amizade.service';
import { AuthService } from '../../services/auth.service';
import { ToastService } from '../../services/toast.service';
import { Amizade } from '../../models/amizade.model';

interface Notificacao {
  id: string;
  remetenteId: string;
  remetenteNome: string;
  tipo: 'AMIZADE';
  mensagem: string;
}

@Component({
  selector: 'app-notificacoes',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './notificacoes.component.html',
  styleUrl: './notificacoes.component.css'
})
export class NotificacoesComponent implements OnInit, OnDestroy {
  notificacoes: Notificacao[] = [];
  mostrarDropdown = false;
  currentUserId: string | null = null;
  private readonly destroy$ = new Subject<void>();

  constructor(
    private amizadeService: AmizadeService,
    private authService: AuthService,
    private toast: ToastService,
    @Inject(PLATFORM_ID) private platformId: object
  ) { }

  ngOnInit(): void {
    if (isPlatformBrowser(this.platformId)) {
      this.currentUserId = this.authService.getUsuarioId();

      if (this.currentUserId) {
        this.carregarNotificacoes();
        // Polling resiliente: catchError dentro do switchMap impede encerramento definitivo em falhas transitórias
        interval(30000)
          .pipe(
            takeUntil(this.destroy$),
            switchMap(() =>
              this.amizadeService.listarPendentes(this.currentUserId!).pipe(
                catchError(() => of(null))
              )
            )
          )
          .subscribe((pendentes) => {
            if (pendentes) {
              this.processarPendentes(pendentes);
            }
          });
      }
    }
  }

  carregarNotificacoes(): void {
    if (!this.currentUserId) return;

    this.amizadeService.listarPendentes(this.currentUserId)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (pendentes) => this.processarPendentes(pendentes),
        error: () => { }
      });
  }

  private processarPendentes(pendentes: Amizade[]): void {
    this.notificacoes = pendentes
      .filter(p => String(p.destinatarioId) === this.currentUserId && Boolean(p.id))
      .map(p => ({
        id: String(p.id),
        remetenteId: String(p.solicitanteId),
        remetenteNome: p.solicitanteNome || 'Usuário',
        tipo: 'AMIZADE' as const,
        mensagem: `${p.solicitanteNome || 'Alguém'} enviou uma solicitação de amizade`
      }));
  }

  toggleDropdown(): void {
    this.mostrarDropdown = !this.mostrarDropdown;
  }

  aceitarAmizade(notificacao: Notificacao): void {
    this.amizadeService.aceitarSolicitacao(notificacao.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: () => {
          this.notificacoes = this.notificacoes.filter(n => n.id !== notificacao.id);
          this.toast.success('Solicitação de amizade aceita!');
        },
        error: () => this.toast.error('Erro ao aceitar amizade')
      });
  }

  recusarAmizade(notificacao: Notificacao): void {
    this.amizadeService.recusarSolicitacao(notificacao.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: () => {
          this.notificacoes = this.notificacoes.filter(n => n.id !== notificacao.id);
          this.toast.info('Solicitação de amizade recusada');
        },
        error: () => this.toast.error('Erro ao recusar amizade')
      });
  }

  trackByNotificacaoId(_index: number, notificacao: Notificacao): string {
    return notificacao.id;
  }

  get totalNotificacoes(): number {
    return this.notificacoes.length;
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }
}
