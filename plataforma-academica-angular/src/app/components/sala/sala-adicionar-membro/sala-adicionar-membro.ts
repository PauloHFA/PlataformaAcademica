import { Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterModule, Router } from '@angular/router';
import { SalaService } from '../../../services/sala.service';
import { UsuarioService } from '../../../services/usuario.service';
import { AuthService } from '../../../services/auth.service';
import { Usuario } from '../../../models/usuario.model';

@Component({
  selector: 'app-sala-adicionar-membro',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './sala-adicionar-membro.html',
  styleUrl: './sala-adicionar-membro.css'
})
export class SalaAdicionarMembroComponent implements OnInit, OnDestroy {
  usuarios: Usuario[] = [];
  usuariosFiltrados: Usuario[] = [];
  busca = '';
  carregando = false;
  mensagem = '';
  salaId: string | null = null;
  private redirectTimer?: ReturnType<typeof setTimeout>;

  constructor(
    private route: ActivatedRoute,
    private salaService: SalaService,
    private usuarioService: UsuarioService,
    private authService: AuthService,
    private router: Router
  ) {
    this.salaId = this.route.snapshot.paramMap.get('id');
  }

  ngOnInit(): void {
    this.carregarUsuarios();
  }

  ngOnDestroy(): void {
    if (this.redirectTimer) {
      clearTimeout(this.redirectTimer);
    }
  }

  carregarUsuarios(): void {
    this.carregando = true;
    this.usuarioService.listarUsuarios().subscribe({
      next: (usuarios) => {
        this.usuarios = usuarios;
        this.usuariosFiltrados = usuarios;
        this.carregando = false;
      },
      error: () => {
        this.mensagem = 'Erro ao carregar usuários';
        this.carregando = false;
      }
    });
  }

  filtrarUsuarios(): void {
    const termo = this.busca.toLowerCase().trim();
    if (!termo) {
      this.usuariosFiltrados = this.usuarios;
    } else {
      this.usuariosFiltrados = this.usuarios.filter(u =>
        u.nome?.toLowerCase().includes(termo) ||
        u.email?.toLowerCase().includes(termo) ||
        u.id?.toString().includes(termo)
      );
    }
  }

  adicionarMembro(membroId: number | string): void {
    if (!this.salaId) return;

    const criadorId = this.authService.getUsuarioId();
    if (!criadorId) {
      this.mensagem = 'Você precisa estar logado';
      return;
    }

    this.carregando = true;
    this.salaService.adicionarMembro(this.salaId, membroId, criadorId).subscribe({
      next: () => {
        this.mensagem = 'Membro adicionado com sucesso';
        this.redirectTimer = setTimeout(() => this.router.navigate([`/salas/${this.salaId}`]), 1500);
      },
      error: (err: Error) => {
        this.mensagem = err.message || 'Erro ao adicionar membro';
        this.carregando = false;
      }
    });
  }
}
