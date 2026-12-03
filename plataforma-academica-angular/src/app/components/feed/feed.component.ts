import { Component, OnInit, PLATFORM_ID, Inject } from '@angular/core';
import { CommonModule, isPlatformBrowser } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { environment } from '../../../environments/environment';
import { AuthService } from '../../services/auth.service';
import { ToastService } from '../../services/toast.service';
import { PostagemService } from '../../services/postagem.service';
import { ComentarioService } from '../../services/comentario.service';
import { BadgeService } from '../../services/badge.service';
import { Postagem } from '../../models/postagem.model';
import { Comentario } from '../../models/comentario.model';
import { Badge } from '../../models/badge.model';
import { TimeAgoPipe } from '../../pipes/time-ago.pipe';
import { MarkdownPipe } from '../../pipes/markdown.pipe';
import { forkJoin, of, switchMap, map, catchError } from 'rxjs';

@Component({
  selector: 'app-feed',
  standalone: true,
  imports: [CommonModule, FormsModule, TimeAgoPipe, MarkdownPipe],
  templateUrl: './feed.component.html',
  styleUrl: './feed.component.css'
})
export class FeedComponent implements OnInit {
  postagens: Postagem[] = [];
  carregando = true;
  currentUserId: string | null = null;
  filtro: 'todas' | 'amigos' | 'curtidas' = 'todas';

  // Form nova postagem
  mostrarForm = false;
  novaPostagem: Postagem = { titulo: '', conteudo: '' };
  enviando = false;
  previewImagem: string | null = null;
  selectedFile: File | null = null;

  // Comentários
  mostrarComentarios: { [key: string]: boolean } = {};
  comentarios: { [key: string]: Comentario[] | undefined } = {};
  novoComentario: { [key: string]: string | undefined } = {};

  constructor(
    private postagemService: PostagemService,
    private comentarioService: ComentarioService,
    private badgeService: BadgeService,
    private authService: AuthService,
    private toast: ToastService,
    @Inject(PLATFORM_ID) private platformId: object
  ) { }

  ngOnInit(): void {
    this.currentUserId = this.getCurrentUserId();
    this.usuarioNome = this.getCurrentUserName();
    this.carregarPostagens();
  }

  usuarioNome: string | null = null;

  getCurrentUserId(): string | null {
    return this.authService.getUsuarioId();
  }

  getCurrentUserName(): string | null {
    return this.authService.getUsuario()?.nome || null;
  }

  carregarPostagens(): void {
    this.carregando = true;
    const backendOrigin = environment.apiUrl.replace(/\/api\/?$/, '');
    let observable;

    if (this.filtro === 'amigos' && this.currentUserId) {
      observable = this.postagemService.listarDeAmigos(this.currentUserId);
    } else if (this.filtro === 'curtidas') {
      observable = this.postagemService.listarMaisCurtidas();
    } else {
      observable = this.postagemService.listarTodas();
    }

    observable.pipe(
      map(postagens => postagens.map(p => ({
        ...p,
        imagemUrl: p.imagemUrl && !p.imagemUrl.startsWith('http')
          ? `${backendOrigin}${p.imagemUrl}`
          : p.imagemUrl
      }))),
      switchMap(postagensWithImage => {
        const uniqueAuthorIds = [...new Set(postagensWithImage.map(p => p.autorId).filter((id): id is string => id !== undefined && id !== null))];
        if (uniqueAuthorIds.length === 0) {
          return of(postagensWithImage);
        }
        const badgeRequests = uniqueAuthorIds.map(id =>
          this.badgeService.buscarBadgesDoUsuario(id).pipe(
            catchError(() => of([] as Badge[]))
          )
        );
        return forkJoin(badgeRequests).pipe(
          map(badgeArrays => {
            const badgeMap = new Map<string, Badge[]>();
            uniqueAuthorIds.forEach((id, index) => {
              badgeMap.set(id, badgeArrays[index]);
            });
            return postagensWithImage.map(post => ({
              ...post,
              autorBadges: badgeMap.get(post.autorId!) || []
            }));
          })
        );
      })
    ).subscribe({
      next: (postagens) => {
        this.postagens = postagens;
        this.carregando = false;
      },
      error: () => {
        this.carregando = false;
      }
    });
  }

  mudarFiltro(filtro: 'todas' | 'amigos' | 'curtidas'): void {
    this.filtro = filtro;
    this.carregarPostagens();
  }

  curtir(id: string | undefined): void {
    if (!id || !this.currentUserId) return;

    this.postagemService.curtir(id, this.currentUserId).subscribe({
      next: (atualizada) => {
        const idx = this.postagens.findIndex(p => p.id === id);
        if (idx !== -1 && atualizada) {
          this.postagens[idx] = {
            ...this.postagens[idx],
            curtidas: atualizada.curtidas
          };
        }
      },
      error: () => {
        this.toast.error('Erro ao curtir postagem');
      }
    });
  }

  toggleForm(): void {
    this.mostrarForm = !this.mostrarForm;
    if (!this.mostrarForm) {
      this.novaPostagem = { titulo: '', conteudo: '' };
      this.previewImagem = null;
      this.selectedFile = null;
    }
  }

  onImagemSelecionada(event: any): void {
    const arquivo: File = event.target.files && event.target.files[0];
    if (arquivo) {
      this.selectedFile = arquivo;
      const leitor = new FileReader();
      leitor.onload = (e: any) => {
        this.previewImagem = e.target.result as string;
      };
      leitor.readAsDataURL(arquivo);
    } else {
      this.selectedFile = null;
      this.previewImagem = null;
    }
  }

  removerImagem(): void {
    this.previewImagem = null;
    this.selectedFile = null;
    this.novaPostagem.imagemUrl = undefined;
  }

  publicar(): void {
    if (!this.novaPostagem.titulo.trim() || !this.novaPostagem.conteudo.trim()) {
      this.toast.warning('Preencha título e conteúdo');
      return;
    }

    if (!this.currentUserId) {
      this.toast.warning('Você precisa estar logado');
      return;
    }

    this.enviando = true;
    this.novaPostagem.autorId = this.currentUserId;

    if (this.selectedFile) {
      const form = new FormData();
      form.append('imagem', this.selectedFile, this.selectedFile.name);
      form.append('titulo', this.novaPostagem.titulo);
      form.append('conteudo', this.novaPostagem.conteudo);
      form.append('autorId', String(this.novaPostagem.autorId));

      this.postagemService.publicarComImagem(form).subscribe({
        next: () => {
          this.toast.success('Postagem publicada com sucesso!');
          this.novaPostagem = { titulo: '', conteudo: '' };
          this.previewImagem = null;
          this.selectedFile = null;
          this.mostrarForm = false;
          this.enviando = false;
          this.carregarPostagens();
        },
        error: () => {
          this.toast.error('Erro ao publicar postagem');
          this.enviando = false;
        }
      });
      return;
    }

    this.postagemService.publicar(this.novaPostagem).subscribe({
      next: () => {
        this.toast.success('Postagem publicada com sucesso!');
        this.novaPostagem = { titulo: '', conteudo: '' };
        this.previewImagem = null;
        this.mostrarForm = false;
        this.enviando = false;
        this.carregarPostagens();
      },
      error: () => {
        this.toast.error('Erro ao publicar postagem');
        this.enviando = false;
      }
    });
  }

  deletar(id: string | undefined): void {
    if (!id || !confirm('Deseja deletar esta postagem?')) return;

    this.postagemService.deletar(id).subscribe({
      next: () => {
        this.toast.success('Postagem removida');
        this.carregarPostagens();
      },
      error: () => {
        this.toast.error('Erro ao deletar postagem');
      }
    });
  }

  toggleComentarios(postagemId: string): void {
    this.mostrarComentarios[postagemId] = !this.mostrarComentarios[postagemId];
    if (this.mostrarComentarios[postagemId] && !this.comentarios[postagemId]) {
      this.carregarComentarios(postagemId);
    }
  }

  carregarComentarios(postagemId: string): void {
    this.comentarioService.listarPorPostagem(postagemId).subscribe({
      next: (comentarios) => {
        this.comentarios[postagemId] = comentarios;
      },
      error: () => {
        this.toast.error('Erro ao carregar comentários');
      }
    });
  }

  adicionarComentario(postagemId: string): void {
    const conteudo = this.novoComentario[postagemId]?.trim();
    if (!conteudo || !this.currentUserId) return;

    const comentario: any = {
      conteudo,
      autor: { id: this.currentUserId },
      postagem: { id: postagemId },
      tipoDestino: 'POSTAGEM'
    };

    this.comentarioService.criar(comentario).subscribe({
      next: () => {
        this.novoComentario[postagemId] = '';
        this.carregarComentarios(postagemId);
      },
      error: () => {
        this.toast.error('Erro ao adicionar comentário');
      }
    });
  }

  deletarComentario(comentarioId: string, postagemId: string): void {
    if (!confirm('Deseja deletar este comentário?')) return;

    this.comentarioService.deletar(comentarioId).subscribe({
      next: () => {
        this.carregarComentarios(postagemId);
      },
      error: () => {
        this.toast.error('Erro ao deletar comentário');
      }
    });
  }

  trackByPostId(index: number, post: Postagem): string | number {
    return post.id ?? index;
  }

  trackByComentarioId(index: number, comentario: Comentario): string | number {
    return comentario.id ?? index;
  }
}
