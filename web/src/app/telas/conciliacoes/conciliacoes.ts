import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ConciliacaoServico } from '../../servicos/conciliacao-servico';
import { detalheDoErro } from '../../servicos/erro';
import { ResumoExecucaoConciliacao } from '../../modelos/conciliacao';

@Component({
  selector: 'app-conciliacoes',
  imports: [FormsModule, RouterLink, DatePipe],
  templateUrl: './conciliacoes.html',
})
export class Conciliacoes {
  private readonly servico = inject(ConciliacaoServico);

  readonly execucoes = signal<ResumoExecucaoConciliacao[]>([]);
  readonly total = signal(0);
  readonly pagina = signal(0);
  readonly tamanho = 20;
  readonly carregando = signal(false);
  readonly erro = signal<string | null>(null);
  readonly aviso = signal<string | null>(null);

  inicioLocal = '';
  fimLocal = '';

  constructor() {
    this.carregar(0);
  }

  carregar(pagina: number): void {
    this.carregando.set(true);
    this.servico.listar(pagina, this.tamanho).subscribe({
      next: (p) => {
        this.execucoes.set(p.content);
        this.total.set(p.totalElements);
        this.pagina.set(p.number);
        this.carregando.set(false);
      },
      error: (e) => { this.erro.set(detalheDoErro(e)); this.carregando.set(false); },
    });
  }

  conciliar(): void {
    this.erro.set(null);
    this.aviso.set(null);

    if (!this.inicioLocal || !this.fimLocal) {
      this.erro.set('informe inicio e fim da janela');
      return;
    }

    this.servico.conciliar({
      inicioPeriodo: new Date(this.inicioLocal).toISOString(),
      fimPeriodo: new Date(this.fimLocal).toISOString(),
    }).subscribe({
      next: (r) => {
        this.aviso.set(
          `execucao ${r.execucaoId}: ${r.totalConciliadas} conciliadas, ${r.totalDivergentes} divergencias`);
        this.carregar(0);
      },
      error: (e) => this.erro.set(detalheDoErro(e)),
    });
  }

  paginaAnterior(): void { if (this.pagina() > 0) this.carregar(this.pagina() - 1); }
  proximaPagina(): void { if ((this.pagina() + 1) * this.tamanho < this.total()) this.carregar(this.pagina() + 1); }
}
