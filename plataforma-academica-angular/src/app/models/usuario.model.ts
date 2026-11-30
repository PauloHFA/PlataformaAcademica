/**
 * Modelo de dados para Usuário da plataforma acadêmica
 * Correspondente ao modelo Java: com.plataforma_academica.plataforma.model.Usuario
 */
export interface Usuario {
  id?: string;
  nome: string;
  sobrenome?: string;
  email: string;
  senha?: string;
  tipoUsuario?: string;
  ativo?: boolean;
  dataNascimento?: string;
  telefone?: string;
  descricao?: string;
  instituicaoEnsino?: string;
  cep?: string;
  pais?: string;
  cidade?: string;
  site?: string;
  avatarUrl?: string;
  avatarBase64?: string;
  plataformaId?: string | number;
  matricula?: string; // Campo para professores
}

/**
 * Resposta de login contendo JWT assinado e metadados do usuário autenticado.
 * Correspondente ao AuthResponseDTO do backend.
 */
export interface LoginResponse {
  token?: string;
  tokenType?: string;
  expiresIn?: number;
  id: string | number;
  nome: string;
  email: string;
  avatarUrl?: string;
  avatarBase64?: string;
  matricula?: string | null;
  isProfessor?: boolean;
  isAdmin?: boolean;
  roles?: string[];
}

/**
 * Objeto para enviar credenciais no login
 */
export interface LoginRequest {
  email: string;
  senha: string;
}
