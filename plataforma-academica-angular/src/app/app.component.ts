import { Component, DestroyRef, Inject, OnInit, PLATFORM_ID, inject } from '@angular/core';
import { RouterOutlet, RouterModule, Router, NavigationEnd } from '@angular/router';
import { CommonModule, isPlatformBrowser } from '@angular/common';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { SidebarComponent } from './components/sidebar/sidebar.component';
import { ChatFlutuanteComponent } from './components/chat-flutuante/chat-flutuante.component';
import { HeaderModernComponent } from './components/header-modern/header-modern.component';
import { ConnectionsPanelComponent } from './components/connections-panel/connections-panel.component';
import { CommandPaletteComponent } from './components/command-palette/command-palette.component';
import { ToastContainerComponent } from './components/toast-container/toast-container.component';
import { LayoutService } from './services/layout.service';
import { routeAnimations } from './animations/route-animations';
import { ThemeService } from './services/theme.service';
import { AuthService } from './services/auth.service';
import { filter } from 'rxjs/operators';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterModule, RouterOutlet, SidebarComponent, ChatFlutuanteComponent, HeaderModernComponent, ConnectionsPanelComponent, CommandPaletteComponent, ToastContainerComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css',
  animations: [routeAnimations]
})
export class AppComponent implements OnInit {
  title = 'ProjetoFinal';
  isLoggedIn = false;
  isAuthenticated = false;
  usuarioNome = '';
  isHomePage = true;
  isSalaPage = false;
  isFocusMode = false;

  private readonly destroyRef = inject(DestroyRef);

  constructor(
    private router: Router,
    private themeService: ThemeService,
    private layoutService: LayoutService,
    private authService: AuthService,
    @Inject(PLATFORM_ID) private platformId: object
  ) { }

  ngOnInit(): void {
    this.checkLoginStatus();

    this.layoutService.focusMode$
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(focusMode => {
        this.isFocusMode = focusMode;
      });

    this.router.events
      .pipe(
        filter(event => event instanceof NavigationEnd),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(() => {
        const cleanPath = this.router.url.split('?')[0];
        this.isSalaPage = cleanPath.startsWith('/salas');
        this.isHomePage = cleanPath === '/' || cleanPath === '/home';
        this.checkLoginStatus();
      });

    this.authService.authState$
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => this.checkLoginStatus());
  }

  checkLoginStatus(): void {
    if (!isPlatformBrowser(this.platformId)) {
      this.isAuthenticated = false;
      this.isLoggedIn = false;
      return;
    }

    const cleanPath = this.router.url.split('?')[0];
    const isPublicPage =
      cleanPath === '/' ||
      cleanPath === '/home' ||
      cleanPath === '/login' ||
      cleanPath === '/cadastro';

    const authenticated = this.authService.isAuthenticated();
    const usuario = this.authService.getUsuario();
    this.usuarioNome = usuario?.nome?.split(' ')[0] || 'U';
    this.isAuthenticated = authenticated;
    this.isLoggedIn = authenticated && !isPublicPage;
  }
}
