export interface ErroImportacao {
  linha: number;
  motivo: string;
}

export interface ResumoImportacao {
  linhasLidas: number;
  criadas: number;
  repetidas: number;
  invalidas: number;
  erros: ErroImportacao[];
}
