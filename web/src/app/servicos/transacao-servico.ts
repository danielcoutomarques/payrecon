import { HttpClient, HttpParams, HttpResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Pagina } from '../modelos/pagina';
import { RequisicaoIngestao, RespostaTransacao } from '../modelos/transacao';

@Injectable({ providedIn: 'root' })
export class TransacaoServico {
  private readonly http = inject(HttpClient);
  private readonly base = '/api/v1/transacoes';

  listar(pagina: number, tamanho: number): Observable<Pagina<RespostaTransacao>> {
    const params = new HttpParams().set('pagina', pagina).set('tamanho', tamanho);
    return this.http.get<Pagina<RespostaTransacao>>(this.base, { params });
  }

  buscar(id: string): Observable<RespostaTransacao> {
    return this.http.get<RespostaTransacao>(`${this.base}/${id}`);
  }

  /** observe: 'response' para a tela distinguir 201 (criada) de 200 (ja existia). */
  ingerir(requisicao: RequisicaoIngestao): Observable<HttpResponse<RespostaTransacao>> {
    return this.http.post<RespostaTransacao>(this.base, requisicao, { observe: 'response' });
  }
}
