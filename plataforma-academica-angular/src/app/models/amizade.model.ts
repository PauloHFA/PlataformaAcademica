export interface Amizade {
  id?: string | number;
  solicitanteId: string | number;
  destinatarioId: string | number;
  solicitanteNome?: string;
  destinatarioNome?: string;
  status?: 'PENDENTE' | 'ACEITO' | 'RECUSADO';
  criadoEm?: string;
}
