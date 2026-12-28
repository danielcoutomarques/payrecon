export interface ContagemPorTipo {
  tipo: string;
  ocorrencias: number;
}

export interface DivergenciaPorChave {
  provedor: string;
  idExterno: string;
  ocorrencias: number;
}

/** Resposta de GET /api/v1/divergencias/resumo. */
export interface ResumoDivergencias {
  totalOcorrencias: number;
  totalExecucoes: number;
  porTipo: ContagemPorTipo[];
  maisFrequentes: DivergenciaPorChave[];
}
