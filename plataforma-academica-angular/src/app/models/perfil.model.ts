import { Usuario } from './usuario.model';

/**
 * DTO para criação e atualização de perfil.
 */
export interface PerfilDTO {
  id?: string | number;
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
  usuarioId?: string | number;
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
}
