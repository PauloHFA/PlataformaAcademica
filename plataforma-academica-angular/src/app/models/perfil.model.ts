import { Usuario } from './usuario.model';
import { Badge } from './badge.model';

/**
 * DTO para criação e atualização de perfil.
 */
export interface PerfilDTO {
  id?: string;
  nome?: string;
  sobrenome?: string;
  email?: string;
  instituicaoEnsino?: string;
  cep?: string;
  pais?: string;
  cidade?: string;
  site?: string;
  telefone?: string;
  dataNascimento?: string;
  descricao?: string;
  avatar?: string;
  bio?: string;
  curso?: string;
  fotoPerfil?: string;
  usuarioId?: string;
  badges?: Badge[];
}

/**
 * Modelo completo de Perfil retornado pelo backend.
 */
export interface Perfil extends Usuario {
  bio?: string;
  curso?: string;
  fotoPerfil?: string;
  dataCriacao?: string;
  dataAtualizacao?: string;
  badges?: Badge[];
}
