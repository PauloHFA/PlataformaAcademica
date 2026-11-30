export interface Mensagem {
  id?: string | number;
  remetenteId: string | number;
  destinatarioId: string | number;
  conteudo: string;
  criadoEm?: string;
  lida?: boolean;
}

export interface ConversaChat {
  usuarioId: string | number;
  usuarioNome: string;
  ultimaMensagem?: string;
  ultimaAtualizado?: string;
}
