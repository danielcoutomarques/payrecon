import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ConciliacaoServico } from '../../servicos/conciliacao-servico';
import { detalheDoErro } from '../../servicos/erro';
import { RespostaConciliacao } from '../../modelos/conciliacao';

@Component({
  selector: 'app-conciliacao-detalhe',
  imports: [RouterLink, DatePipe, DecimalPipe],
  templateUrl: './conciliacao-detalhe.html',
})
export class ConciliacaoDetalhe {
  private readonly rota = inject(ActivatedRoute);
  private readonly servico = inject(ConciliacaoServico);

  readonly execucao = signal<RespostaConciliacao | null>(null);
  readonly erro = signal<string | null>(null);

  constructor() {
    const id = this.rota.snapshot.paramMap.get('id');
    if (!id) {
      this.erro.set('id ausente na rota');
      return;
    }
    this.servico.buscar(id).subscribe({
      next: (e) => this.execucao.set(e),
      error: (e) => this.erro.set(detalheDoErro(e)),
    });
  }
}
