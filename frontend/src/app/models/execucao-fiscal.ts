export type SituacaoExecucao =
  | 'INSCRITA'
  | 'AJUIZADA'
  | 'EM_COBRANCA'
  | 'SUSPENSA'
  | 'QUITADA'
  | 'CANCELADA'
  | 'EXTINTA';

export type TipoTributo = 'IPTU' | 'ISS' | 'ITBI' | 'TAXA' | 'OUTROS';

export interface ExecucaoFiscal {
  id: number;
  numeroCda: string;
  numeroProcesso?: string | null;
  contribuinte: string;
  documento: string;
  tipoTributo: TipoTributo;
  valorOriginal: number;
  dataInscricao: string;
  situacao: SituacaoExecucao;
  observacoes?: string | null;
  criadoEm: string;
  atualizadoEm: string;
}

export interface ExecucaoFiscalRequest {
  numeroCda: string;
  numeroProcesso?: string | null;
  contribuinte: string;
  documento: string;
  tipoTributo: TipoTributo;
  valorOriginal: number;
  dataInscricao: string;
  observacoes?: string | null;
}

export interface PagedResponse<T> {
  content: T[];
  page: {
    size: number;
    number: number;
    totalElements: number;
    totalPages: number;
  };
}

export interface CampoComErro {
  campo: string;
  mensagem: string;
}

export interface ApiError {
  timestamp: string;
  status: number;
  erro: string;
  mensagem: string;
  path: string;
  campos?: CampoComErro[];
}

export const SITUACOES: SituacaoExecucao[] = [
  'INSCRITA',
  'AJUIZADA',
  'EM_COBRANCA',
  'SUSPENSA',
  'QUITADA',
  'CANCELADA',
  'EXTINTA',
];

export const TIPOS_TRIBUTO: TipoTributo[] = ['IPTU', 'ISS', 'ITBI', 'TAXA', 'OUTROS'];

// mesmo fluxo do backend, usado so pra montar as opcoes de transicao na tela
export const TRANSICOES: Record<SituacaoExecucao, SituacaoExecucao[]> = {
  INSCRITA: ['AJUIZADA', 'CANCELADA'],
  AJUIZADA: ['EM_COBRANCA', 'SUSPENSA', 'EXTINTA'],
  EM_COBRANCA: ['QUITADA', 'SUSPENSA', 'EXTINTA'],
  SUSPENSA: ['EM_COBRANCA'],
  QUITADA: [],
  CANCELADA: [],
  EXTINTA: [],
};
