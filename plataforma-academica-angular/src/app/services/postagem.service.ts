import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Postagem } from '../models/postagem.model';
import { PageResponse } from '../models/page.model';

@Injectable({
  providedIn: 'root'
})
export class PostagemService {
  private readonly apiUrl = `${environment.apiUrl}/postagens`;

  constructor(private http: HttpClient) { }

  listarTodas(): Observable<Postagem[]> {
    return this.http.get<Postagem[]>(this.apiUrl);
  }

  listarPaginado(page = 0, size = 20): Observable<PageResponse<Postagem>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageResponse<Postagem>>(`${this.apiUrl}/paginado`, { params });
  }

  buscarPorId(id: string | number): Observable<Postagem> {
    return this.http.get<Postagem>(`${this.apiUrl}/${id}`);
  }

  buscarPorTitulo(titulo: string): Observable<Postagem[]> {
    return this.http.get<Postagem[]>(`${this.apiUrl}/titulo`, { params: { titulo } });
  }

  publicar(postagemOrForm: Postagem | FormData): Observable<Postagem> {
    return this.http.post<Postagem>(this.apiUrl, postagemOrForm);
  }

  publicarComImagem(form: FormData): Observable<Postagem> {
    return this.http.post<Postagem>(this.apiUrl, form);
  }

  atualizar(id: string | number, postagem: Postagem): Observable<Postagem> {
    return this.http.put<Postagem>(`${this.apiUrl}/${id}`, postagem);
  }

  deletar(id: string | number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  curtir(id: string | number, usuarioId: string | number): Observable<Postagem> {
    const params = new HttpParams().set('usuarioId', String(usuarioId));
    return this.http.post<Postagem>(`${this.apiUrl}/${id}/curtir`, null, { params });
  }

  verificarCurtida(postagemId: string | number, usuarioId: string | number): Observable<boolean> {
    return this.http.get<boolean>(`${this.apiUrl}/${postagemId}/curtiu/${usuarioId}`);
  }

  listarDeAmigos(usuarioId: string | number): Observable<Postagem[]> {
    return this.http.get<Postagem[]>(`${this.apiUrl}/amigos/${usuarioId}`);
  }

  listarMaisCurtidas(): Observable<Postagem[]> {
    return this.http.get<Postagem[]>(`${this.apiUrl}/mais-curtidas`);
  }
}
