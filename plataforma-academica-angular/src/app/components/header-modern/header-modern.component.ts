import { Component, DestroyRef, Inject, Input, OnInit, PLATFORM_ID, inject } from '@angular/core';
import { CommonModule, isPlatformBrowser } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { trigger, transition, style, animate } from '@angular/animations';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { LayoutService } from '../../services/layout.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-header-modern',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './header-modern.component.html',
  styleUrl: './header-academic.component.css',
  animations: [
    trigger('slideDown', [
      transition(':enter', [
        style({ transform: 'translateY(-100%)', opacity: 0 }),
        animate('300ms ease-out', style({ transform: 'translateY(0)', opacity: 1 }))
      ])
    ])
  ]
})
export class HeaderModernComponent implements OnInit {
  @Input() isLoggedIn = false;
  @Input() usuarioNome = '';
  mobileMenuOpen = false;
  isFocusMode = false;

  private readonly destroyRef = inject(DestroyRef);

  constructor(
    private router: Router,
    private layoutService: LayoutService,
    private authService: AuthService,
    @Inject(PLATFORM_ID) private platformId: object
  ) { }

  ngOnInit(): void {
    this.layoutService.focusMode$
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(focusMode => {
        this.isFocusMode = focusMode;
      });

    if (isPlatformBrowser(this.platformId) && !this.isLoggedIn) {
      const usuarioData = this.authService.getUsuario();
      if (this.authService.isAuthenticated() && usuarioData) {
        this.isLoggedIn = true;
        this.usuarioNome = usuarioData.nome?.split(' ')[0] || 'Usuário';
      }
    }
  }

  logout(): void {
    this.isLoggedIn = false;
    this.usuarioNome = '';
    this.authService.logout('/');
  }

  toggleMobileMenu(): void {
    this.mobileMenuOpen = !this.mobileMenuOpen;
  }

  toggleFocusMode(): void {
    this.layoutService.toggleFocusMode();
  }

  navigate(path: string): void {
    this.router.navigate([path]);
    this.mobileMenuOpen = false;
  }
}
