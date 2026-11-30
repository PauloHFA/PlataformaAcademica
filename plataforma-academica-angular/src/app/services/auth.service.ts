import { Inject, Injectable, PLATFORM_ID } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { LoginResponse } from '../models/usuario.model';

const TOKEN_KEY = 'auth_token';
const LEGACY_TOKEN_KEY = 'token';
const USER_KEY = 'usuario';
const USER_ID_KEY = 'usuarioId';
const IS_PROFESSOR_KEY = 'isProfessor';
const IS_ADMIN_KEY = 'isAdmin';
const ROLES_KEY = 'roles';

/**
 * Serviço centralizado de autenticação e gestão de sessão (SSR-safe).
 */
@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly authStateSubject = new BehaviorSubject<boolean>(false);
  readonly authState$ = this.authStateSubject.asObservable();

  constructor(
    private http: HttpClient,
    private router: Router,
    @Inject(PLATFORM_ID) private platformId: object
  ) {
    this.authStateSubject.next(this.isAuthenticated());
  }

  /**
   * Troca um código temporário OAuth2 emitido pelo backend por um JWT assinado.
   */
  trocarCodigoOAuth2(code: string): Observable<LoginResponse> {
    return this.http
      .post<LoginResponse>(`${environment.apiUrl}/auth/oauth2/exchange`, { code })
      .pipe(tap(resposta => this.salvarSessao(resposta)));
  }

  /**
   * Salva a sessão autenticada recebida do backend no localStorage (somente no browser).
   */
  salvarSessao(resposta: LoginResponse): void {
    if (!isPlatformBrowser(this.platformId)) {
      return;
    }

    const roles = Array.isArray(resposta.roles) ? resposta.roles : [];
    const isProfessor = Boolean(
      resposta.isProfessor || roles.includes('ROLE_PROFESSOR') || resposta.matricula
    );
    const isAdmin = Boolean(resposta.isAdmin || roles.includes('ROLE_ADMIN'));

    try {
      const sanitizedUser = {
        id: resposta.id,
        nome: resposta.nome,
        email: resposta.email,
        matricula: resposta.matricula ?? null,
        isProfessor,
        isAdmin,
        roles
      };

      localStorage.setItem(USER_KEY, JSON.stringify(sanitizedUser));
      localStorage.setItem(USER_ID_KEY, String(resposta.id));
      localStorage.setItem(IS_PROFESSOR_KEY, String(isProfessor));
      localStorage.setItem(IS_ADMIN_KEY, String(isAdmin));
      localStorage.setItem(ROLES_KEY, JSON.stringify(roles));

      if (resposta.token) {
        localStorage.setItem(TOKEN_KEY, resposta.token);
      }
      localStorage.removeItem(LEGACY_TOKEN_KEY);
      this.authStateSubject.next(this.isAuthenticated());
    } catch {
      this.authStateSubject.next(false);
    }
  }

  getToken(): string | null {
    if (!isPlatformBrowser(this.platformId)) {
      return null;
    }
    try {
      const token = localStorage.getItem(TOKEN_KEY);
      if (!token) {
        return null;
      }
      if (this.isJwtExpired(token)) {
        this.limparStorage();
        return null;
      }
      return token;
    } catch {
      return null;
    }
  }

  isAuthenticated(): boolean {
    if (!isPlatformBrowser(this.platformId)) {
      return false;
    }
    return Boolean(this.getToken() && this.getUsuarioId());
  }

  getUsuarioId(): string | null {
    if (!isPlatformBrowser(this.platformId)) {
      return null;
    }
    try {
      const id = localStorage.getItem(USER_ID_KEY);
      if (!id || id === 'null' || id === 'undefined' || id === 'NaN') {
        return null;
      }
      return id;
    } catch {
      return null;
    }
  }

  getUsuario(): Partial<LoginResponse> | null {
    if (!isPlatformBrowser(this.platformId)) {
      return null;
    }
    try {
      const raw = localStorage.getItem(USER_KEY);
      return raw ? JSON.parse(raw) : null;
    } catch {
      return null;
    }
  }

  isProfessor(): boolean {
    if (!isPlatformBrowser(this.platformId)) {
      return false;
    }
    try {
      return localStorage.getItem(IS_PROFESSOR_KEY) === 'true';
    } catch {
      return false;
    }
  }

  isAdmin(): boolean {
    if (!isPlatformBrowser(this.platformId)) {
      return false;
    }
    try {
      return localStorage.getItem(IS_ADMIN_KEY) === 'true';
    } catch {
      return false;
    }
  }

  /**
   * Encerra a sessão removendo todas as chaves de autenticação e privilégios.
   */
  logout(redirectTo: string = '/login'): void {
    this.limparStorage();
    this.authStateSubject.next(false);
    if (redirectTo) {
      this.router.navigate([redirectTo]);
    }
  }

  private limparStorage(): void {
    if (!isPlatformBrowser(this.platformId)) {
      return;
    }
    try {
      localStorage.removeItem(TOKEN_KEY);
      localStorage.removeItem(LEGACY_TOKEN_KEY);
      localStorage.removeItem(USER_KEY);
      localStorage.removeItem(USER_ID_KEY);
      localStorage.removeItem(IS_PROFESSOR_KEY);
      localStorage.removeItem(IS_ADMIN_KEY);
      localStorage.removeItem(ROLES_KEY);
    } catch {
      // Ignora erros de storage bloqueado
    }
  }

  private isJwtExpired(token: string): boolean {
    const parts = token.split('.');
    if (parts.length !== 3) {
      return true;
    }
    try {
      const base64 = parts[1].replace(/-/g, '+').replace(/_/g, '/');
      const payload = JSON.parse(atob(base64));
      if (typeof payload.exp !== 'number') {
        return false;
      }
      const nowSeconds = Math.floor(Date.now() / 1000);
      return payload.exp <= nowSeconds;
    } catch {
      return true;
    }
  }
}
