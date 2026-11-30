import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Mensagem, ConversaChat } from '../models/mensagem.model';

@Injectable({
  providedIn: 'root'
})
export class ChatService {
  private readonly apiUrl = `${environment.apiUrl}/mensagens`;

  constructor(private http: HttpClient) { }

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
