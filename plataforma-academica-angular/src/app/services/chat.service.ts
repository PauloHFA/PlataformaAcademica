import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Mensagem, ConversaChat } from '../models/mensagem.model';

export interface ChatContact {
  usuarioId: string;
  usuarioNome: string;
  usuarioRole?: string;
  avatar?: string;
  status?: string;
}

@Injectable({
  providedIn: 'root'
})
export class ChatService {
  private readonly apiUrl = `${environment.apiUrl}/mensagens`;
  private readonly mensagensSubject = new BehaviorSubject<Mensagem[]>([]);
  mensagens$ = this.mensagensSubject.asObservable();
  private readonly chatsAbertosSubject = new BehaviorSubject<ChatContact[]>([]);
  chatsAbertos$ = this.chatsAbertosSubject.asObservable();
  private readonly limiteChats = 3;

  constructor(private http: HttpClient) { }

  abrirChat(contact: ChatContact): void {
    const atuais = this.chatsAbertosSubject.value.filter(chat => chat.usuarioId !== contact.usuarioId);
    this.chatsAbertosSubject.next([...atuais, contact].slice(-this.limiteChats));
  }

  fecharChat(usuarioId: string): void {
    this.chatsAbertosSubject.next(this.chatsAbertosSubject.value.filter(chat => chat.usuarioId !== usuarioId));
  }

  alternarChatMinimizado(usuarioId: string): void {
    const contato = this.chatsAbertosSubject.value.find(chat => chat.usuarioId === usuarioId);
    if (contato) this.abrirChat(contato);
  }

  enviarMensagem(mensagem: Mensagem): Observable<Mensagem> {
    return this.http.post<Mensagem>(`${this.apiUrl}/enviar`, mensagem);
  }

  obterMensagens(usuarioId: string | number, amigoId: string | number): Observable<Mensagem[]> {
    return this.http.get<Mensagem[]>(`${this.apiUrl}/${usuarioId}/${amigoId}`);
  }

  obterConversas(usuarioId: string | number): Observable<ConversaChat[]> {
    return this.http.get<ConversaChat[]>(`${this.apiUrl}/conversas/${usuarioId}`);
  }
}
