import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ResumoDivergencias } from '../modelos/divergencia';

@Injectable({ providedIn: 'root' })
export class DivergenciaServico {
  private readonly http = inject(HttpClient);
  private readonly base = '/api/v1/divergencias';

  /**
   * As duas datas sao opcionais; quando vem, viram query string no formato
   * ISO que o backend converte para OffsetDateTime.
   */
  resumo(inicioPeriodo?: string, fimPeriodo?: string): Observable<ResumoDivergencias> {
    let params = new HttpParams();
    if (inicioPeriodo) params = params.set('inicioPeriodo', inicioPeriodo);
    if (fimPeriodo) params = params.set('fimPeriodo', fimPeriodo);
    return this.http.get<ResumoDivergencias>(`${this.base}/resumo`, { params });
  }
}
