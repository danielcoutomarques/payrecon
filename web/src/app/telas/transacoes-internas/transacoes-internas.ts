import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { TransacaoInternaServico } from '../../servicos/transacao-interna-servico';
import { detalheDoErro } from '../../servicos/erro';
import { RespostaTransacao } from '../../modelos/transacao';

/** Listagem paginada da fonte interna, sem formulario: e so leitura. */
@Component({
  selector: 'app-transacoes-internas',
  imports: [DatePipe, DecimalPipe],
  templateUrl: './transacoes-internas.html',
})
export class TransacoesInternas {
  private readonly servico = inject(TransacaoInternaServico);

  readonly transacoes = signal<RespostaTransacao[]>([]);
  readonly total = signal(0);
  readonly pagina = signal(0);
  readonly tamanho = 20;
  readonly carregando = signal(false);
  readonly erro = signal<string | null>(null);

  constructor() {
    this.carregar(0);
  }

  carregar(pagina: number): void {
    this.carregando.set(true);
    this.erro.set(null);
    this.servico.listar(pagina, this.tamanho).subscribe({
      next: (p) => {
        this.transacoes.set(p.content);
        this.total.set(p.totalElements);
        this.pagina.set(p.number);
        this.carregando.set(false);
      },
      error: (e) => { this.erro.set(detalheDoErro(e)); this.carregando.set(false); },
    });
  }

  paginaAnterior(): void { if (this.pagina() > 0) this.carregar(this.pagina() - 1); }
  proximaPagina(): void { if ((this.pagina() + 1) * this.tamanho < this.total()) this.carregar(this.pagina() + 1); }
}
