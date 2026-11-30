import { Routes } from '@angular/router';
import { authGuard, professorGuard } from './guards/auth.guard';

/**
 * Rotas principais da aplicação SPA com lazy loading (loadComponent)
 * e proteção por guards de autenticação e papel.
 */
export const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./components/home/home.component').then(m => m.HomeComponent)
  },
  {
    path: 'home',
    redirectTo: '',
    pathMatch: 'full'
  },
  {
    path: 'login',
    loadComponent: () => import('./components/login/login.component').then(m => m.LoginComponent)
  },
  {
    path: 'cadastro',
    loadComponent: () => import('./components/cadastro/cadastro.component').then(m => m.CadastroComponent)
  },
  {
    path: 'usuarios',
    canActivate: [authGuard],
    loadComponent: () => import('./components/usuario/usuario-list/usuario-list').then(m => m.UsuarioListComponent)
  },
  {
    path: 'salas',
    canActivate: [authGuard],
    loadComponent: () => import('./components/sala/sala-list/sala-list').then(m => m.SalaListComponent)
  },
  {
    path: 'salas/criar',
    canActivate: [authGuard, professorGuard],
    loadComponent: () => import('./components/sala/sala-criar/sala-criar').then(m => m.SalaCriarComponent)
  },
  {
    path: 'salas/:id',
    canActivate: [authGuard],
    loadComponent: () => import('./components/sala/sala-detalhes/sala-detalhes').then(m => m.SalaDetalhesComponent)
  },
  {
    path: 'salas/:id/solicitacoes',
    canActivate: [authGuard, professorGuard],
    loadComponent: () => import('./components/solicitacoes-sala/solicitacoes-sala.component').then(m => m.SolicitacoesSalaComponent)
  },
  {
    path: 'salas/:id/adicionar-membro',
    canActivate: [authGuard, professorGuard],
    loadComponent: () => import('./components/sala/sala-adicionar-membro/sala-adicionar-membro').then(m => m.SalaAdicionarMembroComponent)
  },
  {
    path: 'salas/:id/atividades',
    canActivate: [authGuard],
    loadComponent: () => import('./components/sala/atividade-list/atividade-list').then(m => m.AtividadeListComponent)
  },
  {
    path: 'salas/:id/atividades/criar',
    canActivate: [authGuard, professorGuard],
    loadComponent: () => import('./components/sala/atividade-criar/atividade-criar').then(m => m.AtividadeCriarComponent)
  },
  {
    path: 'salas/:id/atividades/:atividadeId',
    canActivate: [authGuard],
    loadComponent: () => import('./components/sala/atividade-detalhes/atividade-detalhes.component').then(m => m.AtividadeDetalhesComponent)
  },
  {
    path: 'salas/:id/atividades/:atividadeId/submissoes',
    canActivate: [authGuard, professorGuard],
    loadComponent: () => import('./components/submissoes-atividade/submissoes-atividade.component').then(m => m.SubmissoesAtividadeComponent)
  },
  {
    path: 'salas/:id/dashboard',
    canActivate: [authGuard],
    loadComponent: () => import('./components/dashboard/dashboard').then(m => m.DashboardComponent)
  },
  {
    path: 'perfil',
    canActivate: [authGuard],
    loadComponent: () => import('./components/perfil/perfil.component').then(m => m.PerfilComponent)
  },
  {
    path: 'perfil-criar',
    canActivate: [authGuard],
    loadComponent: () => import('./components/perfil-editar/perfil-editar.component').then(m => m.PerfilEditarComponent)
  },
  {
    path: 'perfil-editar',
    canActivate: [authGuard],
    loadComponent: () => import('./components/perfil-editar/perfil-editar.component').then(m => m.PerfilEditarComponent)
  },
  {
    path: 'feed',
    canActivate: [authGuard],
    loadComponent: () => import('./components/feed/feed.component').then(m => m.FeedComponent)
  },
  {
    path: 'amigos',
    canActivate: [authGuard],
    loadComponent: () => import('./components/amigos/amigos.component').then(m => m.AmigosComponent)
  },
  {
    path: 'comunidades',
    canActivate: [authGuard],
    loadComponent: () => import('./comunidades/comunidades-list/comunidades-list.component').then(m => m.ComunidadesListComponent)
  },
  {
    path: 'calendario',
    canActivate: [authGuard],
    loadComponent: () => import('./components/calendario-academico/calendario-academico.component').then(m => m.CalendarioAcademicoComponent)
  },
  { path: '**', redirectTo: '' }
];
