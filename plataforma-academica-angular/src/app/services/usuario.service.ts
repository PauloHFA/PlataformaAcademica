import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { environment } from '../../environments/environment';
import { Usuario, LoginRequest, LoginResponse } from '../models/usuario.model';

/**
 * Serviço de integração com API de Usuários do backend Spring Boot.
 */
@Injectable({
  providedIn: 'root'
})
export class UsuarioService {

  private readonly baseUrl = environment.apiUrl;

  constructor(private http: HttpClient) { }

  cadastrarUsuario(usuario: Usuario, endpoint: 'usuarios' | 'professores' = 'usuarios'): Observable<Usuario> {
    const url = `${this.baseUrl}/${endpoint}/cadastro`;
    return this.http.post<Usuario>(url, usuario)
      .pipe(catchError((erro) => this.tratarErro(erro)));
  }

  login(email: string, senha: string): Observable<LoginResponse> {
    const credenciais: LoginRequest = { email, senha };
    return this.http.post<LoginResponse>(`${this.baseUrl}/usuarios/login`, credenciais)
      .pipe(catchError((erro) => this.tratarErro(erro)));
  }

  loginProfessor(email: string, senha: string): Observable<LoginResponse> {
    const credenciais: LoginRequest = { email, senha };
    return this.http.post<LoginResponse>(`${this.baseUrl}/professores/login`, credenciais)
      .pipe(catchError((erro) => this.tratarErro(erro)));
  }

  buscarPorId(id: string | number): Observable<Usuario> {
    return this.http.get<Usuario>(`${this.baseUrl}/usuarios/${id}`)
      .pipe(catchError((erro) => this.tratarErro(erro)));
  }

  listarUsuarios(): Observable<Usuario[]> {
    return this.http.get<Usuario[]>(`${this.baseUrl}/usuarios`)
      .pipe(catchError((erro) => this.tratarErro(erro)));
  }

  private tratarErro(erro: HttpErrorResponse) {
    let mensagem = 'Erro desconhecido';

    if (typeof ErrorEvent !== 'undefined' && erro.error instanceof ErrorEvent) {
      mensagem = `Erro: ${erro.error.message}`;
    } else if (erro.status === 0) {
      mensagem = `Não foi possível conectar ao servidor. Verifique se o backend está rodando em ${this.baseUrl}`;
    } else if (erro.status === 404) {
      mensagem = 'Endpoint não encontrado. Verifique se o backend está configurado corretamente.';
    } else if (erro.status === 500) {
      mensagem = 'Erro no servidor. Tente novamente mais tarde.';
    } else if (erro.status === 401 && typeof erro.error === 'string') {
      mensagem = erro.error;
    } else if (erro.error?.message) {
      mensagem = erro.error.message;
    } else if (typeof erro.error === 'string') {
      mensagem = erro.error;
    } else {
      mensagem = `Erro ao processar requisição (${erro.status}). Tente novamente.`;
    }

    return throwError(() => new Error(mensagem));
  }
}
