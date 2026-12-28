import { HttpErrorResponse } from '@angular/common/http';
import { Problema } from '../modelos/problema';

/** Extrai a mensagem legivel de um erro HTTP, sem mostrar objeto cru na tela. */
export function detalheDoErro(erro: unknown): string {
  if (erro instanceof HttpErrorResponse) {
    const corpo = erro.error as Partial<Problema> | string | null;
    if (corpo && typeof corpo === 'object' && corpo.detail) {
      return corpo.detail;
    }
    if (erro.status === 0) {
      return 'nao foi possivel falar com o backend (ele esta rodando na 8080?)';
    }
    return `falha ${erro.status}`;
  }
  return 'erro inesperado';
}
