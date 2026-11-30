import { inject } from '@angular/core';
import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { catchError } from 'rxjs/operators';
import { throwError } from 'rxjs';
import { environment } from '../../environments/environment';
import { AuthService } from '../services/auth.service';

/**
 * Interceptor funcional de autenticação e tratamento de 401.
 * - Envia Authorization: Bearer apenas para requisições destinadas à API da aplicação.
 * - Realiza logout automático em respostas 401 de endpoints protegidos.
 */
export const authAndLoggingInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);

  const isApiRequest =
    req.url.startsWith(environment.apiUrl) ||
    req.url.startsWith('/api/') ||
    req.url.includes('/api/');

  const token = isApiRequest ? authService.getToken() : null;

  const authReq = token
    ? req.clone({
        setHeaders: {
          Authorization: `Bearer ${token}`
        }
      })
    : req;

  return next(authReq).pipe(
    catchError((error: HttpErrorResponse) => {
      const isAuthEndpoint =
        authReq.url.includes('/login') ||
        authReq.url.includes('/cadastro') ||
        authReq.url.includes('/auth/oauth2/exchange');

      if (error.status === 401 && !isAuthEndpoint && authService.isAuthenticated()) {
        authService.logout('/login');
      }

      return throwError(() => error);
    })
  );
};
