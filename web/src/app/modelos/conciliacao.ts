export type TipoDivergencia =
  | 'SOMENTE_PROVEDOR'
  | 'SOMENTE_INTERNO'
  | 'VALOR_DIVERGENTE'
  | 'SITUACAO_DIVERGENTE';

export interface DivergenciaResumo {
  tipo: TipoDivergencia;
  provedor: string;
  idExterno: string;
  valorProvedor: number | null;
  valorInterno: number | null;
  situacaoProvedor: string | null;
  situacaoInterno: string | null;
}

export interface RequisicaoConciliacao {
  inicioPeriodo: string;
  fimPeriodo: string;
}

export interface RespostaConciliacao {
  execucaoId: string;
  inicioPeriodo: string;
  fimPeriodo: string;
  totalConciliadas: number;
  totalDivergentes: number;
  divergencias: DivergenciaResumo[];
}

export interface ResumoExecucaoConciliacao {
  execucaoId: string;
  inicioPeriodo: string;
  fimPeriodo: string;
  totalConciliadas: number;
  totalDivergentes: number;
}
