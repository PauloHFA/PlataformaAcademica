export interface Comentario {
  id?: string | number;
  conteudo: string;
  autorId: string | number;
  autorNome?: string;
  autor?: { id: string | number; nome: string };
  saladeAulaId?: string | number;
  atividadeId?: string | number;
  postagemId?: string | number;
  tipoDestino?: string;
  dataCriacao?: string;
}
