import { Component, HostListener, OnInit, PLATFORM_ID, Inject } from '@angular/core';
import { CommonModule, isPlatformBrowser } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { environment } from '../../../environments/environment';
import { SubmissaoAtividadeService } from '../../services/submissao-atividade.service';
import { ToastService } from '../../services/toast.service';
import { SubmissaoAtividade } from '../../models/submissao-atividade.model';

@Component({
  selector: 'app-submissoes-atividade',
  standalone: true,
  imports: [CommonModule, RouterModule, FormsModule],
  templateUrl: './submissoes-atividade.component.html',
  styleUrl: './submissoes-atividade.component.css'
})
export class SubmissoesAtividadeComponent implements OnInit {
  submissoes: SubmissaoAtividade[] = [];
  carregando = true;
  atividadeId: string | null = null;
  salaId: string | null = null;
  submissaoSelecionada: SubmissaoAtividade | null = null;
  nota: number | null = null;
  feedback: string = '';

  constructor(
    private route: ActivatedRoute,
    private submissaoService: SubmissaoAtividadeService,
    private toast: ToastService,
    @Inject(PLATFORM_ID) private platformId: object
  ) { }

  @HostListener('document:keydown.escape')
  onEscapeKey(): void {
    if (this.submissaoSelecionada) {
      this.fecharModal();
    }
  }

  ngOnInit(): void {
    this.route.paramMap.subscribe(params => {
      this.salaId = params.get('id');
      this.atividadeId = params.get('atividadeId');
      if (this.atividadeId) {
        this.carregarSubmissoes();
      }
    });
  }

  carregarSubmissoes(): void {
    if (!this.atividadeId) return;
    this.carregando = true;
    this.submissaoService.listarPorAtividade(this.atividadeId).subscribe({
      next: (data) => {
        this.submissoes = data;
        this.carregando = false;
      },
      error: (err) => {
        console.error('Erro ao carregar submissões:', err);
        this.carregando = false;
      }
    });
  }

  selecionarSubmissao(submissao: SubmissaoAtividade): void {
    this.submissaoSelecionada = submissao;
    this.nota = submissao.nota ?? null;
    this.feedback = submissao.feedback || '';
  }

  fecharModal(): void {
    this.submissaoSelecionada = null;
    this.nota = null;
    this.feedback = '';
  }

  salvarAvaliacao(): void {
    if (!this.submissaoSelecionada?.id || this.nota === null) return;

    this.submissaoService.corrigirSubmissao(this.submissaoSelecionada.id, this.nota, this.feedback).subscribe({
      next: () => {
        this.toast.success('Avaliação salva com sucesso!');
        this.fecharModal();
        this.carregarSubmissoes();
      },
      error: (err) => {
        this.toast.error('Erro ao salvar avaliação: ' + (err.error?.error || err.error || err.message));
      }
    });
  }

  marcarComoRecebida(submissaoId: string): void {
    this.submissaoService.marcarComoRecebida(submissaoId).subscribe({
      next: () => {
        this.toast.success('Submissão marcada como recebida!');
        this.carregarSubmissoes();
      },
      error: (err) => {
        this.toast.error('Erro: ' + (err.error?.error || err.error || err.message));
      }
    });
  }

  trackBySubmissaoId(index: number, submissao: SubmissaoAtividade): string | number {
    return submissao.id ?? index;
  }

  getDocumentoUrl(url: string): string {
    if (!url) return '';
    if (url.startsWith('http://') || url.startsWith('https://')) return url;
    const backendOrigin = environment.apiUrl.replace(/\/api\/?$/, '');
    return `${backendOrigin}${url.startsWith('/') ? url : '/' + url}`;
  }
}
