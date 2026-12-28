export type SituacaoTransacao =
  | 'PENDENTE'
  | 'AUTORIZADA'
  | 'CAPTURADA'
  | 'ESTORNADA'
  | 'RECUSADA';

export const SITUACOES: SituacaoTransacao[] = [
  'PENDENTE', 'AUTORIZADA', 'CAPTURADA', 'ESTORNADA', 'RECUSADA',
];

/** Corpo do POST /api/v1/transacoes. */
export interface RequisicaoIngestao {
  provedor: string;
  idExterno: string;
  valor: number;
  moeda: string;
  situacao: SituacaoTransacao;
  ocorridaEm: string;
}

export interface RespostaTransacao {
  id: string;
  provedor: string;
  idExterno: string;
  valor: number;
  moeda: string;
  situacao: SituacaoTransacao;
  ocorridaEm: string;
  criadaEm: string;
}
