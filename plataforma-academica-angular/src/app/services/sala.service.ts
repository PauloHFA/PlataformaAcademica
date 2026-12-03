import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpParams } from '@angular/common/http';
import { catchError, Observable, throwError } from 'rxjs';
import { environment } from '../../environments/environment';
import { SalaDeAula } from '../models/sala.model';
import { Atividade } from '../models/atividade.model';
import { Usuario } from '../models/usuario.model';
import { PageResponse } from '../models/page.model';

@Injectable({
  providedIn: 'root'
})
export class SalaService {
  private readonly baseUrl = `${environment.apiUrl}/saladeaula`;

  constructor(private http: HttpClient) { }

  listarSalas(): Observable<SalaDeAula[]> {
    return this.http.get<SalaDeAula[]>(this.baseUrl)
      .pipe(catchError((err) => this.handleError(err)));
  }

  listarSalasPaginado(page = 0, size = 20): Observable<PageResponse<SalaDeAula>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageResponse<SalaDeAula>>(`${this.baseUrl}/paginado`, { params })
      .pipe(catchError((err) => this.handleError(err)));
  }

  buscarPorId(id: string | number): Observable<SalaDeAula> {
    return this.http.get<SalaDeAula>(`${this.baseUrl}/${id}`)
      .pipe(catchError((err) => this.handleError(err)));
  }

  criarSala(sala: SalaDeAula, criadorId: string | number): Observable<SalaDeAula> {
    return this.http.post<SalaDeAula>(`${this.baseUrl}/criar/${criadorId}`, sala)
      .pipe(catchError((err) => this.handleError(err)));
  }

  deletarSala(id: string | number, usuarioId: string | number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}/usuario/${usuarioId}`)
      .pipe(catchError((err) => this.handleError(err)));
  }

  adicionarMembro(salaId: string | number, membroId: string | number, criadorId: string | number): Observable<SalaDeAula> {
    return this.http.post<SalaDeAula>(`${this.baseUrl}/${salaId}/add-membro/${membroId}/criador/${criadorId}`, {})
      .pipe(catchError((err) => this.handleError(err)));
  }

  listarMembros(salaId: string | number): Observable<Usuario[]> {
    return this.http.get<Usuario[]>(`${this.baseUrl}/${salaId}/membros`)
      .pipe(catchError((err) => this.handleError(err)));
  }

  removerMembro(salaId: string | number, membroId: string | number, criadorId: string | number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${salaId}/remover-membro/${membroId}/criador/${criadorId}`)
      .pipe(catchError((err) => this.handleError(err)));
  }

  criarAtividade(salaId: string | number, criadorId: string | number, atividade: Atividade): Observable<Atividade> {
    return this.http.post<Atividade>(`${this.baseUrl}/${salaId}/atividade/criar/${criadorId}`, atividade)
      .pipe(catchError((err) => this.handleError(err)));
  }

  criarAtividadeComDocumento(salaId: string | number, criadorId: string | number, formData: FormData): Observable<Atividade> {
    return this.http.post<Atividade>(`${this.baseUrl}/${salaId}/atividade/criar/${criadorId}`, formData)
      .pipe(catchError((err) => this.handleError(err)));
  }

  listarAtividades(salaId: string | number): Observable<Atividade[]> {
    return this.http.get<Atividade[]>(`${this.baseUrl}/${salaId}/atividades`)
      .pipe(catchError((err) => this.handleError(err)));
  }

  buscarAtividade(atividadeId: string | number): Observable<Atividade> {
    return this.http.get<Atividade>(`${this.baseUrl}/atividade/${atividadeId}`)
      .pipe(catchError((err) => this.handleError(err)));
  }

  atualizarAtividade(salaId: string | number, criadorId: string | number, atividade: Atividade): Observable<Atividade> {
    return this.http.put<Atividade>(`${this.baseUrl}/${salaId}/atividade/atualizar/${criadorId}`, atividade)
      .pipe(catchError((err) => this.handleError(err)));
  }

  deletarAtividade(atividadeId: string | number, criadorId: string | number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/atividade/${atividadeId}/criador/${criadorId}`)
      .pipe(catchError((err) => this.handleError(err)));
  }

  private handleError(err: HttpErrorResponse) {
    let errorMessage = 'Erro desconhecido ao processar requisição';

    if (typeof ErrorEvent !== 'undefined' && err.error instanceof ErrorEvent) {
      errorMessage = `Erro de rede: ${err.error.message}`;
    } else if (err.status === 0 || err.statusText === 'Unknown Error') {
      errorMessage = `Não foi possível conectar ao servidor em ${environment.apiUrl}.`;
    } else if (err.status >= 500) {
      errorMessage = `Erro no servidor (${err.status}). Tente novamente mais tarde.`;
    } else if (err.status === 404) {
      errorMessage = 'Recurso não encontrado';
    } else if (err.status === 401 || err.status === 403) {
      errorMessage = 'Acesso não autorizado';
    } else if (err.error && typeof err.error === 'string') {
      errorMessage = err.error;
    } else if (err.error?.message) {
      errorMessage = err.error.message;
    } else if (err.message) {
      errorMessage = err.message;
    } else {
      errorMessage = `Erro na requisição: ${err.status} ${err.statusText}`;
    }

    return throwError(() => new Error(errorMessage));
  }
}
