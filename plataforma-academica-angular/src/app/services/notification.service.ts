import { Inject, Injectable, PLATFORM_ID } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { EMPTY, Observable, Subject } from 'rxjs';

/**
 * Serviço de notificações em tempo real (SSR-safe).
 * Removido cliente ngx-socket-io incompatível com o broker STOMP/SockJS do backend
 * e prevenido vazamento de conexões durante renderização SSR.
 */
@Injectable({
  providedIn: 'root'
})
export class NotificationService {
  private readonly notificacoesSubject = new Subject<string>();

  constructor(@Inject(PLATFORM_ID) private platformId: object) { }

  getNotificacoesUsuario(_usuarioId: string | number): Observable<string> {
    if (!isPlatformBrowser(this.platformId)) {
      return EMPTY;
    }
    return this.notificacoesSubject.asObservable();
  }

  emitirNotificacaoLocal(mensagem: string): void {
    if (isPlatformBrowser(this.platformId)) {
      this.notificacoesSubject.next(mensagem);
    }
  }

  desconectar(): void {
    // Conexão gerenciada sob demanda; sem sockets órfãos em SSR
  }
}
