export interface Atividade {
  id?: string | number;
  titulo: string;
  descricao: string;
  tipoDocumentoSubmissao?: string;
  dataEntrega: string;
  pontos?: number;
  dataCriacao?: string;
  criadoPorId?: string | number;
  salaId?: string | number;
  autorId?: string | number;
  autorNome?: string;
  salaNome?: string;
  documentoUrl?: string;
}
