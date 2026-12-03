import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { ToastMessage, ToastService } from '../../services/toast.service';

@Component({
  selector: 'app-toast-container',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="toast-stack" role="region" aria-label="Notificações do sistema" aria-live="polite">
      <div
        *ngFor="let toast of toastService.toasts$ | async; trackBy: trackById"
        class="toast-item"
        [ngClass]="'toast-' + toast.type"
        [attr.role]="toast.type === 'error' ? 'alert' : 'status'"
      >
        <span class="toast-text">{{ toast.text }}</span>
        <button
          type="button"
          class="toast-close"
          aria-label="Fechar notificação"
          (click)="toastService.dismiss(toast.id)"
        >
          ×
        </button>
      </div>
    </div>
  `,
  styles: [`
    .toast-stack {
      position: fixed;
      top: 1rem;
      right: 1rem;
      z-index: 9999;
      display: flex;
      flex-direction: column;
      gap: 0.625rem;
      max-width: min(380px, calc(100vw - 2rem));
      pointer-events: none;
    }
    .toast-item {
      pointer-events: auto;
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 0.75rem;
      padding: 0.75rem 1rem;
      border-radius: 0.5rem;
      color: #ffffff;
      font-size: 0.9rem;
      font-weight: 500;
      box-shadow: 0 8px 24px rgba(15, 23, 42, 0.2);
      animation: scaleIn 0.2s ease-out;
    }
    .toast-success { background: #15803d; }
    .toast-error { background: #b91c1c; }
    .toast-warning { background: #b45309; }
    .toast-info { background: #1d4ed8; }
    .toast-close {
      background: transparent;
      border: none;
      color: inherit;
      font-size: 1.25rem;
      line-height: 1;
      cursor: pointer;
      padding: 0 0.25rem;
    }
    .toast-close:focus-visible {
      outline: 2px solid #ffffff;
      outline-offset: 2px;
      border-radius: 0.25rem;
    }
  `]
})
export class ToastContainerComponent {
  readonly toastService = inject(ToastService);

  trackById(_index: number, toast: ToastMessage): number {
    return toast.id;
  }
}
