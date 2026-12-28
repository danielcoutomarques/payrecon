import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  RequisicaoConciliacao, RespostaConciliacao, ResumoExecucaoConciliacao,
} from '../modelos/conciliacao';
import { Pagina } from '../modelos/pagina';

@Injectable({ providedIn: 'root' })
export class ConciliacaoServico {
  private readonly http = inject(HttpClient);
  private readonly base = '/api/v1/conciliacoes';

  conciliar(requisicao: RequisicaoConciliacao): Observable<RespostaConciliacao> {
    return this.http.post<RespostaConciliacao>(this.base, requisicao);
  }

  listar(pagina: number, tamanho: number): Observable<Pagina<ResumoExecucaoConciliacao>> {
    const params = new HttpParams().set('pagina', pagina).set('tamanho', tamanho);
    return this.http.get<Pagina<ResumoExecucaoConciliacao>>(this.base, { params });
  }

  buscar(id: string): Observable<RespostaConciliacao> {
    return this.http.get<RespostaConciliacao>(`${this.base}/${id}`);
  }
}
