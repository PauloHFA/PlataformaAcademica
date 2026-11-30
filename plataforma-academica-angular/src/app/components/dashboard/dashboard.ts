import { Component, Inject, OnDestroy, OnInit, PLATFORM_ID } from '@angular/core';
import { CommonModule, isPlatformBrowser } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { ActivatedRoute } from '@angular/router';
import { Subscription } from 'rxjs';
import { DashboardService } from '../../services/dashboard.service';
import { DashboardAluno } from '../../models/dashboard-aluno.model';
import { DashboardSala, AlunoDashboardResumo } from '../../models/dashboard-sala.model';
import { Frequencia } from '../../models/frequencia.model';
import { NotificationService } from '../../services/notification.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule, MatIconModule, MatButtonModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class DashboardComponent implements OnInit, OnDestroy {
  dashboard: DashboardAluno | null = null;
  dashboardSala: DashboardSala | null = null;
  alunosResumo: AlunoDashboardResumo[] = [];
  alunoSelecionadoId: string | number | null = null;
  frequencias: Frequencia[] = [];
  erro = '';
  carregando = true;
  salaId: string | number = '';
  isProfessor = false;
  dataInicio = '';
  dataFim = '';

  notificacoes: string[] = [];
  private readonly subscriptions = new Subscription();
  private readonly timeouts: ReturnType<typeof setTimeout>[] = [];

  constructor(
    private route: ActivatedRoute,
    private dashboardService: DashboardService,
    private notificationService: NotificationService,
    private authService: AuthService,
    @Inject(PLATFORM_ID) private platformId: object
  ) { }

  ngOnInit(): void {
    if (!isPlatformBrowser(this.platformId)) {
      this.carregando = false;
      return;
    }

    this.isProfessor = this.authService.isProfessor() || this.authService.isAdmin();

    this.subscriptions.add(
      this.route.paramMap.subscribe(params => {
        this.salaId = params.get('id') || '';
        this.carregarDashboard();
      })
    );

    const usuarioId = this.authService.getUsuarioId();
    if (usuarioId) {
      this.subscriptions.add(
        this.notificationService.getNotificacoesUsuario(usuarioId).subscribe((mensagem: string) => {
          if (!mensagem) {
            return;
          }
          this.notificacoes.push(mensagem);
          const timer = setTimeout(() => {
            this.notificacoes.shift();
          }, 5000);
          this.timeouts.push(timer);
        })
      );
    }
  }

  ngOnDestroy(): void {
    this.subscriptions.unsubscribe();
    this.timeouts.forEach(timer => clearTimeout(timer));
  }

  carregarDashboard(): void {
    this.carregando = true;
    this.erro = '';
    const inicio = this.dataInicio || undefined;
    const fim = this.dataFim || undefined;

    if (this.isProfessor) {
      this.dashboard = null;
      this.frequencias = [];
      this.carregarDashboardSala(inicio, fim);
      if (this.alunoSelecionadoId) {
        this.carregarDashboardAluno(this.alunoSelecionadoId, inicio, fim);
      }
      return;
    }

    const alunoId = this.authService.getUsuarioId();
    if (!alunoId || !this.salaId) {
      this.erro = 'Aluno ou sala inválidos.';
      this.carregando = false;
      return;
    }

    this.carregarDashboardAluno(alunoId, inicio, fim);
  }

  carregarDashboardSala(inicio?: string, fim?: string): void {
    if (!this.salaId) {
      this.erro = 'Sala inválida.';
      this.carregando = false;
      return;
    }

    this.dashboardService.getDashboardSala(this.salaId, inicio, fim).subscribe({
      next: (data) => {
        this.dashboardSala = data;
        this.alunosResumo = data.alunos || [];
        this.carregando = false;
      },
      error: (err) => {
        this.erro = err.error?.message || err.message || 'Erro ao carregar dados da sala';
        this.carregando = false;
      }
    });
  }

  carregarDashboardAluno(alunoId: string | number, inicio?: string, fim?: string): void {
    if (!alunoId || !this.salaId) {
      this.erro = 'Aluno ou sala inválidos.';
      this.carregando = false;
      return;
    }

    this.carregando = true;
    this.dashboardService.getDashboardAluno(alunoId, this.salaId, inicio, fim).subscribe({
      next: (data) => {
        this.dashboard = data;
        this.carregando = false;
        this.carregarFrequencias(alunoId, inicio, fim);
      },
      error: (err) => {
        this.erro = err.error?.message || err.message || 'Erro ao carregar dashboard';
        this.carregando = false;
      }
    });
  }

  carregarFrequencias(alunoId: string | number, inicio?: string, fim?: string): void {
    this.dashboardService.getFrequencias(alunoId, this.salaId, inicio, fim).subscribe({
      next: (freqs) => {
        this.frequencias = freqs;
      },
      error: () => {
        this.frequencias = [];
      }
    });
  }

  limparFiltros(): void {
    this.dataInicio = '';
    this.dataFim = '';
    this.carregarDashboard();
  }
}
