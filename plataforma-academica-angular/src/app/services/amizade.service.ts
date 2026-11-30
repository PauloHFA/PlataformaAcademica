import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Amizade } from '../models/amizade.model';

@Injectable({
  providedIn: 'root'
})
export class AmizadeService {
  private readonly apiUrl = `${environment.apiUrl}/amizades`;

  constructor(private http: HttpClient) { }

  enviarSolicitacao(solicitanteId: string | number, destinatarioId: string | number): Observable<Amizade> {
    return this.http.post<Amizade>(this.apiUrl, { solicitanteId, destinatarioId });
  }

  responderSolicitacao(id: string | number, acao: 'aceitar' | 'recusar'): Observable<Amizade> {
    return this.http.patch<Amizade>(`${this.apiUrl}/${id}/resposta`, null, { params: { acao } });
  }

  aceitarSolicitacao(id: string | number): Observable<Amizade> {
    return this.responderSolicitacao(id, 'aceitar');
  }

  recusarSolicitacao(id: string | number): Observable<Amizade> {
    return this.responderSolicitacao(id, 'recusar');
  }

  removerAmizade(id: string | number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  listarPendentes(usuarioId: string | number): Observable<Amizade[]> {
    return this.http.get<Amizade[]>(`${this.apiUrl}/pendentes/${usuarioId}`);
  }

  listarAmigos(usuarioId: string | number): Observable<Amizade[]> {
    return this.http.get<Amizade[]>(`${this.apiUrl}/amigos/${usuarioId}`);
  }
}
