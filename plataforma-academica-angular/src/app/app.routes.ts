import { Routes } from '@angular/router';
import { HomeComponent } from './components/home/home.component';
import { LoginComponent } from './components/login/login.component';
import { CadastroComponent } from './components/cadastro/cadastro.component';
import { UsuarioListComponent } from './components/usuario/usuario-list/usuario-list';
import { PerfilComponent } from './components/perfil/perfil.component';
import { PerfilEditarComponent } from './components/perfil-editar/perfil-editar.component';
import { SalaListComponent } from './components/sala/sala-list/sala-list';
import { SalaCriarComponent } from './components/sala/sala-criar/sala-criar';
import { SalaDetalhesComponent } from './components/sala/sala-detalhes/sala-detalhes';
import { SalaAdicionarMembroComponent } from './components/sala/sala-adicionar-membro/sala-adicionar-membro';
import { AtividadeCriarComponent } from './components/sala/atividade-criar/atividade-criar';
import { AtividadeListComponent } from './components/sala/atividade-list/atividade-list';
import { AtividadeDetalhesComponent } from './components/sala/atividade-detalhes/atividade-detalhes.component';
import { FeedComponent } from './components/feed/feed.component';
import { AmigosComponent } from './components/amigos/amigos.component';
import { SolicitacoesSalaComponent } from './components/solicitacoes-sala/solicitacoes-sala.component';
import { SubmissoesAtividadeComponent } from './components/submissoes-atividade/submissoes-atividade.component';
import { DashboardComponent } from './components/dashboard/dashboard';
import { ComunidadesListComponent } from './comunidades/comunidades-list/comunidades-list.component';
import { CalendarioAcademicoComponent } from './components/calendario-academico/calendario-academico.component';
import { authGuard, professorGuard } from './guards/auth.guard';

/**
 * Rotas principais da aplicação SPA protegidas por guards de autenticação e papel.
 */
export const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'home', component: HomeComponent },
  { path: 'login', component: LoginComponent },
  { path: 'cadastro', component: CadastroComponent },
  { path: 'usuarios', component: UsuarioListComponent, canActivate: [authGuard] },
  { path: 'salas', component: SalaListComponent, canActivate: [authGuard] },
  { path: 'salas/criar', component: SalaCriarComponent, canActivate: [authGuard, professorGuard] },
  { path: 'salas/:id', component: SalaDetalhesComponent, canActivate: [authGuard] },
  { path: 'salas/:id/solicitacoes', component: SolicitacoesSalaComponent, canActivate: [authGuard, professorGuard] },
  { path: 'salas/:id/adicionar-membro', component: SalaAdicionarMembroComponent, canActivate: [authGuard, professorGuard] },
  { path: 'salas/:id/atividades', component: AtividadeListComponent, canActivate: [authGuard] },
  { path: 'salas/:id/atividades/criar', component: AtividadeCriarComponent, canActivate: [authGuard, professorGuard] },
  { path: 'salas/:id/atividades/:atividadeId', component: AtividadeDetalhesComponent, canActivate: [authGuard] },
  { path: 'salas/:id/atividades/:atividadeId/submissoes', component: SubmissoesAtividadeComponent, canActivate: [authGuard, professorGuard] },
  { path: 'salas/:id/dashboard', component: DashboardComponent, canActivate: [authGuard] },
  { path: 'perfil', component: PerfilComponent, canActivate: [authGuard] },
  { path: 'perfil-criar', component: PerfilEditarComponent, canActivate: [authGuard] },
  { path: 'perfil-editar', component: PerfilEditarComponent, canActivate: [authGuard] },
  { path: 'feed', component: FeedComponent, canActivate: [authGuard] },
  { path: 'amigos', component: AmigosComponent, canActivate: [authGuard] },
  { path: 'comunidades', component: ComunidadesListComponent, canActivate: [authGuard] },
  { path: 'calendario', component: CalendarioAcademicoComponent, canActivate: [authGuard] },
  { path: '**', redirectTo: '' }
];
