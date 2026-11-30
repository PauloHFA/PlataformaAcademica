import { Component, Inject, OnInit, PLATFORM_ID } from '@angular/core';
import { CommonModule, isPlatformBrowser } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { SalaService } from '../../../services/sala.service';
import { SolicitacaoEntradaService } from '../../../services/solicitacao-entrada.service';
import { AuthService } from '../../../services/auth.service';
import { SalaDeAula } from '../../../models/sala.model';

@Component({
  selector: 'app-sala-list',
  standalone: true,
  imports: [CommonModule, RouterModule, FormsModule],
  templateUrl: './sala-list.html',
  styleUrl: './sala-list.css'
})
export class SalaListComponent implements OnInit {
  salas: SalaDeAula[] = [];
  carregando = true;
  erro = '';
  currentUserId: string | null = null;
  isProfessor = false;
  termoBusca = '';
  abaAtiva: 'todas' | 'minhas' | 'arquivadas' = 'todas';

  constructor(
    private salaService: SalaService,
    private solicitacaoService: SolicitacaoEntradaService,
    private authService: AuthService,
    @Inject(PLATFORM_ID) private platformId: object
  ) { }

  ngOnInit(): void {
    if (isPlatformBrowser(this.platformId)) {
      this.currentUserId = this.authService.getUsuarioId();
      this.isProfessor = this.authService.isProfessor() || this.authService.isAdmin();
    }
    this.carregarSalas();
  }

  selecionarAba(aba: 'todas' | 'minhas' | 'arquivadas'): void {
    this.abaAtiva = aba;
  }

  get totalMinhasSalas(): number {
    return this.salas.filter(
      s => s.criadorId === this.currentUserId || (s.membrosIds && s.membrosIds.includes(this.currentUserId || ''))
    ).length;
  }

  get salasFiltradas(): SalaDeAula[] {
    let resultado = this.salas;

    if (this.abaAtiva === 'minhas') {
      resultado = resultado.filter(
        s => s.criadorId === this.currentUserId || (s.membrosIds && s.membrosIds.includes(this.currentUserId || ''))
      );
    } else if (this.abaAtiva === 'arquivadas') {
      resultado = [];
    }

    if (this.termoBusca && this.termoBusca.trim() !== '') {
      const termo = this.termoBusca.toLowerCase().trim();
      resultado = resultado.filter(s =>
        (s.nome && s.nome.toLowerCase().includes(termo)) ||
        (s.criadorNome && s.criadorNome.toLowerCase().includes(termo))
      );
    }

    return resultado;
  }

  carregarSalas(): void {
    this.carregando = true;
    this.erro = '';
    this.salaService.listarSalas().subscribe({
      next: (data) => {
        this.salas = data || [];
        this.carregando = false;
        this.erro = '';
      },
      error: (err: Error) => {
        this.erro = err.message || 'Erro ao listar salas';
        this.salas = [];
        this.carregando = false;
      }
    });
  }

  deleteSala(sala: SalaDeAula): void {
    if (!sala || !sala.id || !this.currentUserId) return;

    if (String(sala.criadorId) !== String(this.currentUserId)) {
      alert('Apenas o criador da sala pode deletá-la.');
      return;
    }

    const confirmado = confirm(`Tem certeza que deseja deletar a sala "${sala.nome}"?`);
    if (!confirmado) return;

    this.salaService.deletarSala(sala.id, this.currentUserId).subscribe({
      next: () => {
        this.salas = this.salas.filter(s => s.id !== sala.id);
        alert('Sala deletada com sucesso!');
      },
      error: (err: Error) => {
        alert('Erro ao deletar: ' + (err.message || 'Erro desconhecido'));
      }
    });
  }

  solicitarEntrada(sala: SalaDeAula): void {
    if (!sala.id || !this.currentUserId) return;
    this.solicitacaoService.solicitarEntrada(sala.id, this.currentUserId).subscribe({
      next: () => {
        alert('Solicitação enviada com sucesso! Aguarde aprovação do professor.');
      },
      error: (err: Error) => {
        alert(err.message || 'Erro ao enviar solicitação');
      }
    });
  }
}
