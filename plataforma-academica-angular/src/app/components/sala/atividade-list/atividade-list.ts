import { Component, Inject, OnInit, PLATFORM_ID } from '@angular/core';
import { CommonModule, isPlatformBrowser } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { SalaService } from '../../../services/sala.service';
import { ComentarioService } from '../../../services/comentario.service';
import { SalaContextService } from '../../../services/sala-context.service';
import { AuthService } from '../../../services/auth.service';
import { Atividade } from '../../../models/atividade.model';
import { Comentario } from '../../../models/comentario.model';

const EMPTY_COMMENTS: Comentario[] = [];

@Component({
  selector: 'app-atividade-list',
  standalone: true,
  imports: [CommonModule, RouterModule, FormsModule],
  templateUrl: './atividade-list.html',
  styleUrl: './atividade-list.css'
})
export class AtividadeListComponent implements OnInit {
  atividades: Atividade[] = [];
  carregando = true;
  salaId: string | null = null;
  comentariosPorAtividade: Record<string, Comentario[]> = {};
  novoComentarioPorAtividade: Record<string, string> = {};
  usuarioId: string | null = null;
  atividadeExpandida: string | null = null;
  isProfessor = false;

  constructor(
    private route: ActivatedRoute,
    private salaService: SalaService,
    private comentarioService: ComentarioService,
    private salaContext: SalaContextService,
    private authService: AuthService,
    @Inject(PLATFORM_ID) private platformId: object
  ) {
    this.salaId = this.route.snapshot.paramMap.get('id');
    if (isPlatformBrowser(this.platformId)) {
      this.usuarioId = this.authService.getUsuarioId();
    }
  }

  ngOnInit(): void {
    if (isPlatformBrowser(this.platformId)) {
      this.isProfessor = this.authService.isProfessor() || this.authService.isAdmin();
    }
    if (!this.salaId) {
      this.carregando = false;
      return;
    }
    this.salaService.buscarPorId(this.salaId).subscribe({
      next: (s) => this.salaContext.setNomeSala(s.nome),
      error: () => { }
    });
    this.salaService.listarAtividades(this.salaId).subscribe({
      next: (a) => {
        this.atividades = a || [];
        this.carregando = false;
      },
      error: () => {
        this.carregando = false;
      }
    });
  }

  carregarComentarios(atividadeId: string): void {
    this.comentarioService.listarPorAtividade(atividadeId).subscribe({
      next: (c: Comentario[]) => {
        this.comentariosPorAtividade[atividadeId] = c || [];
      },
      error: () => {
        this.comentariosPorAtividade[atividadeId] = [];
      }
    });
  }

  adicionarComentario(atividadeId: string): void {
    const texto = this.novoComentarioPorAtividade[atividadeId];
    if (!texto || !texto.trim() || !this.usuarioId) return;

    const comentario: Comentario = {
      conteudo: texto,
      autorId: this.usuarioId,
      atividadeId,
      tipoDestino: 'ATIVIDADE'
    };

    this.comentarioService.criar(comentario).subscribe({
      next: () => {
        this.novoComentarioPorAtividade[atividadeId] = '';
        this.carregarComentarios(atividadeId);
      },
      error: () => { }
    });
  }

  deletarComentario(id: string, atividadeId: string): void {
    this.comentarioService.deletar(id).subscribe({
      next: () => this.carregarComentarios(atividadeId),
      error: () => { }
    });
  }

  toggleComentarios(atividadeId: string): void {
    const isOpening = this.atividadeExpandida !== atividadeId;
    this.atividadeExpandida = isOpening ? atividadeId : null;
    if (isOpening && !this.comentariosPorAtividade[atividadeId]) {
      this.carregarComentarios(atividadeId);
    }
  }

  getComentarios(atividadeId: string): Comentario[] {
    return this.comentariosPorAtividade[atividadeId] || EMPTY_COMMENTS;
  }
}
