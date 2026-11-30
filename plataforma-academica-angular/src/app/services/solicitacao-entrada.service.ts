import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { SolicitacaoEntrada } from '../models/solicitacao-entrada.model';

@Injectable({
  providedIn: 'root'
})
export class SolicitacaoEntradaService {
  private readonly baseUrl = `${environment.apiUrl}/solicitacoes`;

  constructor(private http: HttpClient) { }

  solicitarEntrada(salaId: string | number, usuarioId: string | number): Observable<SolicitacaoEntrada> {
    return this.http.post<SolicitacaoEntrada>(`${this.baseUrl}/solicitar/${salaId}/${usuarioId}`, {});
  }

  listarPendentes(salaId: string | number): Observable<SolicitacaoEntrada[]> {
    return this.http.get<SolicitacaoEntrada[]>(`${this.baseUrl}/sala/${salaId}/pendentes`);
  }

  aprovar(solicitacaoId: string | number, professorId: string | number): Observable<SolicitacaoEntrada> {
    return this.http.put<SolicitacaoEntrada>(`${this.baseUrl}/${solicitacaoId}/aprovar/${professorId}`, {});
  }

  rejeitar(solicitacaoId: string | number, professorId: string | number): Observable<SolicitacaoEntrada> {
    return this.http.put<SolicitacaoEntrada>(`${this.baseUrl}/${solicitacaoId}/rejeitar/${professorId}`, {});
  }

  minhasSolicitacoes(usuarioId: string | number): Observable<SolicitacaoEntrada[]> {
    return this.http.get<SolicitacaoEntrada[]>(`${this.baseUrl}/usuario/${usuarioId}/minhas`);
  }
}
