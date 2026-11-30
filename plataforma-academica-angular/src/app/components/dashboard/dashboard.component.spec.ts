/// <reference types="jasmine" />

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap } from '@angular/router';
import { of } from 'rxjs';
import { DashboardComponent } from './dashboard';
import { DashboardService } from '../../services/dashboard.service';
import { NotificationService } from '../../services/notification.service';
import { AuthService } from '../../services/auth.service';
import { DashboardAluno } from '../../models/dashboard-aluno.model';
import { DashboardSala } from '../../models/dashboard-sala.model';

describe('DashboardComponent', () => {
  let component: DashboardComponent;
  let fixture: ComponentFixture<DashboardComponent>;
  let dashboardServiceSpy: jasmine.SpyObj<DashboardService>;
  let notificationServiceSpy: jasmine.SpyObj<NotificationService>;
  let authServiceSpy: jasmine.SpyObj<AuthService>;

  beforeEach(async () => {
    const dashboardSpy = jasmine.createSpyObj('DashboardService', [
      'getDashboardAluno',
      'getDashboardSala',
      'getFrequencias'
    ]);
    const notificationSpy = jasmine.createSpyObj('NotificationService', ['getNotificacoesUsuario']);
    const authSpy = jasmine.createSpyObj('AuthService', ['getUsuarioId', 'isProfessor', 'isAdmin']);

    await TestBed.configureTestingModule({
      imports: [DashboardComponent],
      providers: [
        { provide: ActivatedRoute, useValue: { paramMap: of(convertToParamMap({ id: 'sala-1' })) } },
        { provide: DashboardService, useValue: dashboardSpy },
        { provide: NotificationService, useValue: notificationSpy },
        { provide: AuthService, useValue: authSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(DashboardComponent);
    component = fixture.componentInstance;
    dashboardServiceSpy = TestBed.inject(DashboardService) as jasmine.SpyObj<DashboardService>;
    notificationServiceSpy = TestBed.inject(NotificationService) as jasmine.SpyObj<NotificationService>;
    authServiceSpy = TestBed.inject(AuthService) as jasmine.SpyObj<AuthService>;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load student dashboard', async () => {
    const mockDashboard: DashboardAluno = {
      alunoId: 'aluno-1',
      salaId: 'sala-1',
      alunoNome: 'Teste',
      salaNome: 'Sala 1',
      totalAtividades: 5,
      totalSubmissoes: 3,
      totalSubmissoesComNota: 2,
      mediaNota: 8.5,
      totalPresencas: 4,
      totalFaltas: 1,
      percentualPresenca: 80,
      submissoes: [
        { id: 'sub-1', atividadeId: 'ativ-1', nota: 9, feedback: 'Bom', dataSubmissao: '2023-01-01' },
        { id: 'sub-2', atividadeId: 'ativ-2', nota: 8, feedback: 'OK', dataSubmissao: '2023-01-02' }
      ]
    };

    authServiceSpy.isProfessor.and.returnValue(false);
    authServiceSpy.isAdmin.and.returnValue(false);
    authServiceSpy.getUsuarioId.and.returnValue('aluno-1');
    dashboardServiceSpy.getDashboardAluno.and.returnValue(of(mockDashboard));
    dashboardServiceSpy.getFrequencias.and.returnValue(of([]));
    notificationServiceSpy.getNotificacoesUsuario.and.returnValue(of(''));

    component.ngOnInit();
    fixture.detectChanges();
    await fixture.whenStable();

    expect(component.dashboard).toEqual(mockDashboard);
  });

  it('should load room dashboard by default for professor', async () => {
    const mockSalaDashboard: DashboardSala = {
      salaId: 'sala-1',
      salaNome: 'Sala de POO',
      totalAtividades: 1,
      totalSubmissoes: 1,
      totalSubmissoesComNota: 1,
      mediaNotaSala: 8.5,
      totalPresencas: 1,
      totalFaltas: 0,
      percentualPresenca: 100.0,
      alunos: [
        {
          alunoId: 'aluno-1',
          alunoNome: 'João Silva',
          totalSubmissoes: 1,
          totalSubmissoesComNota: 1,
          mediaNota: 8.5,
          percentualPresenca: 100.0
        }
      ]
    };

    authServiceSpy.isProfessor.and.returnValue(true);
    authServiceSpy.isAdmin.and.returnValue(false);
    authServiceSpy.getUsuarioId.and.returnValue('prof-1');
    dashboardServiceSpy.getDashboardSala.and.returnValue(of(mockSalaDashboard));
    dashboardServiceSpy.getFrequencias.and.returnValue(of([]));
    notificationServiceSpy.getNotificacoesUsuario.and.returnValue(of(''));

    component.ngOnInit();
    fixture.detectChanges();
    await fixture.whenStable();

    expect(dashboardServiceSpy.getDashboardSala).toHaveBeenCalledWith('sala-1', undefined, undefined);
    expect(component.dashboardSala).toEqual(mockSalaDashboard);
    expect(component.carregando).toBeFalse();
  });

  it('should subscribe to notifications', () => {
    authServiceSpy.isProfessor.and.returnValue(false);
    authServiceSpy.isAdmin.and.returnValue(false);
    authServiceSpy.getUsuarioId.and.returnValue('aluno-1');
    dashboardServiceSpy.getDashboardAluno.and.returnValue(of({} as DashboardAluno));
    dashboardServiceSpy.getFrequencias.and.returnValue(of([]));
    notificationServiceSpy.getNotificacoesUsuario.and.returnValue(of('Nova notificação'));

    component.ngOnInit();

    expect(notificationServiceSpy.getNotificacoesUsuario).toHaveBeenCalledWith('aluno-1');
  });
});
