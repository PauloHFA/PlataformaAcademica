export interface SalaDeAula {
  id?: string | number;
  nome: string;
  codigoSala?: string;
  criadorId?: string | number;
  criadorNome?: string;
  membrosIds?: (string | number)[];
  membrosNomes?: string[];
  atividadesIds?: (string | number)[];
}
