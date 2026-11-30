import { Component, DestroyRef, Inject, OnDestroy, OnInit, PLATFORM_ID, inject } from '@angular/core';
import { CommonModule, isPlatformBrowser } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ChatService, ChatContact } from '../../services/chat.service';
import { AmizadeService } from '../../services/amizade.service';
import { AuthService } from '../../services/auth.service';
import { Mensagem, ConversaChat } from '../../models/mensagem.model';

@Component({
  selector: 'app-chat-flutuante',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './chat-flutuante.component.html',
  styleUrl: './chat-flutuante.component.css'
})
export class ChatFlutuanteComponent implements OnInit, OnDestroy {
  aberto = false;
  chatsAbertos: ChatContact[] = [];
  minimizados = new Set<string>();
  conversas: ConversaChat[] = [];
  conversaSelecionada: ConversaChat | null = null;
  mensagens: Mensagem[] = [];
  novaMensagem = '';
  usuarioId = '';
  carregando = false;
  private scrollTimer?: ReturnType<typeof setTimeout>;
  private readonly destroyRef = inject(DestroyRef);

  constructor(
    private chatService: ChatService,
    private amizadeService: AmizadeService,
    private authService: AuthService,
    @Inject(PLATFORM_ID) private platformId: object
  ) { }

  ngOnInit(): void {
    this.chatService.chatsAbertos$
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(chats => {
        this.chatsAbertos = chats;
        this.aberto = chats.length > 0;
        if (chats.length > 0 && !this.conversaSelecionada) {
          this.selecionarContato(chats[chats.length - 1]);
        }
      });

    if (isPlatformBrowser(this.platformId)) {
      this.usuarioId = this.authService.getUsuarioId() || '';
      if (this.usuarioId) {
        this.carregarConversas();
      }
    }
  }

  ngOnDestroy(): void {
    if (this.scrollTimer) {
      clearTimeout(this.scrollTimer);
    }
  }

  carregarConversas(): void {
    this.amizadeService.listarAmigos(this.usuarioId).subscribe({
      next: (amizades) => {
        this.conversas = amizades
          .filter(a => String(a.solicitanteId) === this.usuarioId || String(a.destinatarioId) === this.usuarioId)
          .map(amizade => {
            const ehSolicitante = String(amizade.solicitanteId) === this.usuarioId;
            return {
              usuarioId: ehSolicitante ? amizade.destinatarioId : amizade.solicitanteId,
              usuarioNome: (ehSolicitante ? amizade.destinatarioNome : amizade.solicitanteNome) || 'Usuário'
            };
          });
      },
      error: () => {
        this.conversas = [];
      }
    });
  }

  selecionarConversa(conversa: ConversaChat): void {
    this.conversaSelecionada = conversa;
    this.carregarMensagens();
  }

  selecionarContato(contato: ChatContact): void {
    this.conversaSelecionada = { usuarioId: contato.usuarioId, usuarioNome: contato.usuarioNome };
    this.minimizados.delete(contato.usuarioId);
    this.carregarMensagens();
  }

  minimizar(contato: ChatContact): void {
    this.minimizados.add(contato.usuarioId);
  }

  fechar(contato: ChatContact): void {
    this.chatService.fecharChat(contato.usuarioId);
    if (this.conversaSelecionada?.usuarioId === contato.usuarioId) {
      this.conversaSelecionada = null;
    }
  }

  trackByChat(_: number, chat: ChatContact): string {
    return chat.usuarioId;
  }

  carregarMensagens(): void {
    if (!this.conversaSelecionada || !this.usuarioId) return;
    this.chatService.obterMensagens(this.usuarioId, this.conversaSelecionada.usuarioId).subscribe({
      next: (msgs) => {
        this.mensagens = msgs;
        this.agendarScroll();
      },
      error: () => {
        this.mensagens = [];
      }
    });
  }

  enviarMensagem(): void {
    if (!this.novaMensagem.trim() || !this.conversaSelecionada || !this.usuarioId) return;

    const mensagem: Mensagem = {
      remetenteId: this.usuarioId,
      destinatarioId: this.conversaSelecionada.usuarioId,
      conteudo: this.novaMensagem
    };

    this.chatService.enviarMensagem(mensagem).subscribe({
      next: (msg) => {
        this.mensagens.push(msg);
        this.novaMensagem = '';
        this.agendarScroll();
      },
      error: () => { }
    });
  }

  handleKeyDown(event: Event): void {
    const keyboardEvent = event as KeyboardEvent;
    if (keyboardEvent.shiftKey) {
      return;
    }
    event.preventDefault();
    this.enviarMensagem();
  }

  private agendarScroll(): void {
    if (!isPlatformBrowser(this.platformId)) return;
    if (this.scrollTimer) {
      clearTimeout(this.scrollTimer);
    }
    this.scrollTimer = setTimeout(() => this.scrollParaBaixo(), 100);
  }

  scrollParaBaixo(): void {
    if (!isPlatformBrowser(this.platformId)) return;
    const container = document.querySelector('.mensagens-container');
    if (container) {
      container.scrollTop = container.scrollHeight;
    }
  }

  toggleChat(): void {
    this.aberto = !this.aberto;
  }

  fecharChat(): void {
    this.aberto = false;
    this.conversaSelecionada = null;
  }
}
