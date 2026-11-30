export interface AlunoDashboardResumo {
  alunoId: string | number;
  alunoNome: string;
  totalSubmissoes: number;
  totalSubmissoesComNota: number;
  mediaNota: number;
  percentualPresenca: number;
}

export interface DashboardSala {
  salaId: string | number;
  salaNome: string;
  totalAtividades: number;
  totalSubmissoes: number;
  totalSubmissoesComNota: number;
  mediaNotaSala: number;
  totalPresencas: number;
  totalFaltas: number;
  percentualPresenca: number;
  alunos: AlunoDashboardResumo[];
}
