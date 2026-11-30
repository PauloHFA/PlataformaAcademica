import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { environment } from '../../environments/environment';
import { Perfil, PerfilDTO } from '../models/perfil.model';

@Injectable({
  providedIn: 'root'
})
export class PerfilService {
  private readonly baseUrl = `${environment.apiUrl}/perfis`;

  constructor(private http: HttpClient) { }

  listarTodos(): Observable<Perfil[]> {
    return this.http.get<Perfil[]>(this.baseUrl)
      .pipe(catchError((erro) => this.tratarErro(erro)));
  }

  criar(dto: PerfilDTO): Observable<Perfil> {
    return this.http.post<Perfil>(this.baseUrl, dto)
      .pipe(catchError((erro) => this.tratarErro(erro)));
  }

  buscarPorId(id: string | number): Observable<Perfil> {
    return this.http.get<Perfil>(`${this.baseUrl}/${id}`)
      .pipe(catchError((erro) => this.tratarErro(erro)));
  }

  atualizar(dto: PerfilDTO): Observable<Perfil> {
    const perfilId = dto.id ?? dto.usuarioId;
    if (perfilId === undefined || perfilId === null || perfilId === '') {
      return throwError(() => new Error('ID do perfil é obrigatório para atualização.'));
    }
    return this.http.put<Perfil>(`${this.baseUrl}/${perfilId}`, dto)
      .pipe(catchError((erro) => this.tratarErro(erro)));
  }

  buscarPorCurso(curso: string): Observable<Perfil[]> {
    return this.http.get<Perfil[]>(`${this.baseUrl}/curso/${encodeURIComponent(curso)}`)
      .pipe(catchError((erro) => this.tratarErro(erro)));
  }

  buscarPorUsuarioId(usuarioId: string | number): Observable<Perfil> {
    return this.http.get<Perfil>(`${this.baseUrl}/usuario/${usuarioId}`)
      .pipe(catchError((erro) => this.tratarErro(erro)));
  }

  existePerfil(usuarioId: string | number): Observable<boolean> {
    return this.http.get<boolean>(`${this.baseUrl}/existe/${usuarioId}`)
      .pipe(catchError((erro) => this.tratarErro(erro)));
  }

  private tratarErro(erro: HttpErrorResponse) {
    let mensagem = 'Erro desconhecido ao processar perfil';

    if (typeof ErrorEvent !== 'undefined' && erro.error instanceof ErrorEvent) {
      mensagem = `Erro: ${erro.error.message}`;
    } else if (erro.status === 404) {
      mensagem = 'Perfil não encontrado.';
    } else if (erro.status === 0) {
      mensagem = `Não foi possível conectar ao servidor em ${this.baseUrl}.`;
    } else if (erro.status === 500) {
      mensagem = 'Erro no servidor. Tente novamente mais tarde.';
    } else if (erro.error?.message) {
      mensagem = erro.error.message;
    } else {
      mensagem = `Erro ao processar requisição (${erro.status}). Tente novamente.`;
    }

    return throwError(() => new Error(mensagem));
  }
}
