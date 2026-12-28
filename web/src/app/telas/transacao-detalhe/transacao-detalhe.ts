import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { TransacaoServico } from '../../servicos/transacao-servico';
import { detalheDoErro } from '../../servicos/erro';
import { RespostaTransacao } from '../../modelos/transacao';

/** Detalhe de uma transacao do provedor, lido por GET /api/v1/transacoes/{id}. */
@Component({
  selector: 'app-transacao-detalhe',
  imports: [RouterLink, DatePipe, DecimalPipe],
  templateUrl: './transacao-detalhe.html',
})
export class TransacaoDetalhe {
  private readonly rota = inject(ActivatedRoute);
  private readonly servico = inject(TransacaoServico);

  readonly transacao = signal<RespostaTransacao | null>(null);
  readonly erro = signal<string | null>(null);

  constructor() {
    const id = this.rota.snapshot.paramMap.get('id');
    if (!id) {
      this.erro.set('id ausente na rota');
      return;
    }
    this.servico.buscar(id).subscribe({
      next: (t) => this.transacao.set(t),
      error: (e) => this.erro.set(detalheDoErro(e)),
    });
  }
}
