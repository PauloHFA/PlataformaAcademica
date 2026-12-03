import { Inject, Injectable, PLATFORM_ID } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { BehaviorSubject } from 'rxjs';

export type ToastType = 'success' | 'error' | 'info' | 'warning';

export interface ToastMessage {
  id: number;
  text: string;
  type: ToastType;
}

/**
 * Serviço de notificações toast não-bloqueantes e acessíveis (substitui window.alert).
 */
@Injectable({
  providedIn: 'root'
})
export class ToastService {
  private nextId = 1;
  private readonly toastsSubject = new BehaviorSubject<ToastMessage[]>([]);
  readonly toasts$ = this.toastsSubject.asObservable();
  private readonly timers = new Map<number, ReturnType<typeof setTimeout>>();

  constructor(@Inject(PLATFORM_ID) private platformId: object) {}

  show(text: string, type: ToastType = 'info', durationMs: number = 4000): number {
    const id = this.nextId++;
    const current = this.toastsSubject.value;
    this.toastsSubject.next([...current, { id, text, type }]);

    if (isPlatformBrowser(this.platformId) && durationMs > 0) {
      const timer = setTimeout(() => this.dismiss(id), durationMs);
      this.timers.set(id, timer);
    }
    return id;
  }

  success(text: string, durationMs: number = 3500): number {
    return this.show(text, 'success', durationMs);
  }

  error(text: string, durationMs: number = 5000): number {
    return this.show(text, 'error', durationMs);
  }

  info(text: string, durationMs: number = 3500): number {
    return this.show(text, 'info', durationMs);
  }

  warning(text: string, durationMs: number = 4500): number {
    return this.show(text, 'warning', durationMs);
  }

  dismiss(id: number): void {
    const timer = this.timers.get(id);
    if (timer !== undefined) {
      clearTimeout(timer);
      this.timers.delete(id);
    }
    this.toastsSubject.next(this.toastsSubject.value.filter(t => t.id !== id));
  }

  clear(): void {
    this.timers.forEach(timer => clearTimeout(timer));
    this.timers.clear();
    this.toastsSubject.next([]);
  }
}
