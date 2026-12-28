import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Pagina } from '../modelos/pagina';
import { RespostaTransacao } from '../modelos/transacao';

/**
 * Leitura da fonte interna (transacao_interna), o que o extrato CSV gravou.
 * Reusa o tipo RespostaTransacao porque a linha tem o mesmo formato da
 * transacao do provedor.
 */
@Injectable({ providedIn: 'root' })
export class TransacaoInternaServico {
  private readonly http = inject(HttpClient);
  private readonly base = '/api/v1/transacoes-internas';

  listar(pagina: number, tamanho: number): Observable<Pagina<RespostaTransacao>> {
    const params = new HttpParams().set('pagina', pagina).set('tamanho', tamanho);
    return this.http.get<Pagina<RespostaTransacao>>(this.base, { params });
  }
}
