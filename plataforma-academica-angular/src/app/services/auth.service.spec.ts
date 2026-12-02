import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter, Router } from '@angular/router';
import { AuthService } from './auth.service';
import { environment } from '../../environments/environment';

function createJwtWithExp(expSeconds: number): string {
  const header = btoa(JSON.stringify({ alg: 'HS256', typ: 'JWT' }));
  const payload = btoa(JSON.stringify({ sub: 'user-1', exp: expSeconds }));
  return `${header}.${payload}.signature`;
}

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;
  let router: Router;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])]
    });
    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  it('should save valid session and report authenticated', () => {
    const validToken = createJwtWithExp(Math.floor(Date.now() / 1000) + 3600);
    service.salvarSessao({
      id: '00000000-0000-0000-0000-000000000001',
      nome: 'Prof. Maria',
      email: 'maria@escola.edu',
      token: validToken,
      roles: ['ROLE_PROFESSOR'],
      isProfessor: true,
      isAdmin: false
    });

    expect(service.isAuthenticated()).toBeTrue();
    expect(service.isProfessor()).toBeTrue();
    expect(service.isAdmin()).toBeFalse();
    expect(service.getUsuarioId()).toBe('00000000-0000-0000-0000-000000000001');
    expect(service.getToken()).toBe(validToken);
  });

  it('should reject expired JWT and clear storage', () => {
    const expiredToken = createJwtWithExp(Math.floor(Date.now() / 1000) - 60);
    service.salvarSessao({
      id: '00000000-0000-0000-0000-000000000002',
      nome: 'Aluno',
      email: 'aluno@escola.edu',
      token: expiredToken,
      roles: ['ROLE_USER']
    });

    expect(service.getToken()).toBeNull();
    expect(service.isAuthenticated()).toBeFalse();
    expect(localStorage.getItem('auth_token')).toBeNull();
  });

  it('should remove all auth keys on logout and redirect', () => {
    const navigateSpy = spyOn(router, 'navigate');
    const validToken = createJwtWithExp(Math.floor(Date.now() / 1000) + 3600);
    service.salvarSessao({
      id: '00000000-0000-0000-0000-000000000003',
      nome: 'Admin',
      email: 'admin@escola.edu',
      token: validToken,
      roles: ['ROLE_ADMIN'],
      isAdmin: true
    });

    service.logout('/login');

    expect(service.isAuthenticated()).toBeFalse();
    expect(service.isAdmin()).toBeFalse();
    expect(service.isProfessor()).toBeFalse();
    expect(localStorage.getItem('usuario')).toBeNull();
    expect(localStorage.getItem('auth_token')).toBeNull();
    expect(navigateSpy).toHaveBeenCalledWith(['/login']);
  });

  it('should exchange OAuth2 code via backend endpoint', () => {
    const validToken = createJwtWithExp(Math.floor(Date.now() / 1000) + 3600);
    service.trocarCodigoOAuth2('temp-code-123').subscribe(res => {
      expect(res.email).toBe('oauth@escola.edu');
    });

    const req = httpMock.expectOne(`${environment.apiUrl}/auth/oauth2/exchange`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ code: 'temp-code-123' });
    req.flush({
      id: '00000000-0000-0000-0000-000000000004',
      nome: 'OAuth User',
      email: 'oauth@escola.edu',
      token: validToken,
      roles: ['ROLE_USER']
    });

    expect(service.isAuthenticated()).toBeTrue();
  });
});
