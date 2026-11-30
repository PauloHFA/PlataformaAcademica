import { Component, OnInit, PLATFORM_ID, Inject } from '@angular/core';
import { CommonModule, isPlatformBrowser } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { trigger, transition, style, animate } from '@angular/animations';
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
  isLoggedIn = false;
  usuarioNome = '';
  mobileMenuOpen = false;

  constructor(
    private router: Router,
    private authService: AuthService,
    @Inject(PLATFORM_ID) private platformId: object
  ) { }

  ngOnInit(): void {
    this.checkLoginStatus();
  }

  checkLoginStatus(): void {
    if (isPlatformBrowser(this.platformId)) {
      const usuarioData = this.authService.getUsuario();
      if (this.authService.isAuthenticated() && usuarioData) {
        this.isLoggedIn = true;
        this.usuarioNome = usuarioData.nome?.split(' ')[0] || 'Usuário';
      } else {
        this.isLoggedIn = false;
        this.usuarioNome = '';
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

  navigate(path: string): void {
    this.router.navigate([path]);
    this.mobileMenuOpen = false;
  }
}
