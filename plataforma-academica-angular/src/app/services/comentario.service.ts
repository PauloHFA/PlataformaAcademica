import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Comentario } from '../models/comentario.model';

export type { Comentario };

@Injectable({
  providedIn: 'root'
})
export class ComentarioService {
  private readonly apiUrl = `${environment.apiUrl}/comentario`;

  constructor(private http: HttpClient) { }

  criar(comentario: Comentario): Observable<Comentario> {
    return this.http.post<Comentario>(this.apiUrl, comentario);
  }

  listarPorSala(salaId: string | number): Observable<Comentario[]> {
    return this.http.get<Comentario[]>(`${this.apiUrl}/sala/${salaId}`);
  }

  listarAtividadesGerais(salaId: string | number): Observable<Comentario[]> {
    return this.http.get<Comentario[]>(`${this.apiUrl}/sala/${salaId}/atividades-gerais`);
  }

  listarPorAtividade(atividadeId: string | number): Observable<Comentario[]> {
    return this.http.get<Comentario[]>(`${this.apiUrl}/atividade/${atividadeId}`);
  }

  listarPorPostagem(postagemId: string | number): Observable<Comentario[]> {
    return this.http.get<Comentario[]>(`${this.apiUrl}/postagem/${postagemId}`);
  }

  deletar(id: string | number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
