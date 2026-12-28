import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ResumoImportacao } from '../modelos/importacao';

@Injectable({ providedIn: 'root' })
export class ImportacaoServico {
  private readonly http = inject(HttpClient);

  importar(arquivo: File): Observable<ResumoImportacao> {
    const dados = new FormData();
    dados.append('arquivo', arquivo);
    return this.http.post<ResumoImportacao>('/api/v1/transacoes/importacao', dados);
  }
}
