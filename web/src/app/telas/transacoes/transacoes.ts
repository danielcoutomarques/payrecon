import { DecimalPipe, DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { TransacaoServico } from '../../servicos/transacao-servico';
import { detalheDoErro } from '../../servicos/erro';
import { RespostaTransacao, SITUACOES, SituacaoTransacao } from '../../modelos/transacao';

@Component({
  selector: 'app-transacoes',
  imports: [FormsModule, RouterLink, DatePipe, DecimalPipe],
  templateUrl: './transacoes.html',
})
export class Transacoes {
  private readonly servico = inject(TransacaoServico);

  readonly transacoes = signal<RespostaTransacao[]>([]);
  readonly total = signal(0);
  readonly pagina = signal(0);
  readonly tamanho = 20;
  readonly carregando = signal(false);
  readonly erro = signal<string | null>(null);
  readonly aviso = signal<string | null>(null);
  readonly situacoes = SITUACOES;

  formulario = {
    provedor: 'stripe',
    idExterno: '',
    valor: 0,
    moeda: 'BRL',
    situacao: 'CAPTURADA' as SituacaoTransacao,
    ocorridaEmLocal: '',
  };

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
      error: (e) => {
        this.erro.set(detalheDoErro(e));
        this.carregando.set(false);
      },
    });
  }

  ingerir(): void {
    this.erro.set(null);
    this.aviso.set(null);

    if (!this.formulario.ocorridaEmLocal) {
      this.erro.set('informe a data em que a transacao ocorreu');
      return;
    }

    this.servico.ingerir({
      provedor: this.formulario.provedor.trim(),
      idExterno: this.formulario.idExterno.trim(),
      valor: Number(this.formulario.valor),
      moeda: this.formulario.moeda.trim().toUpperCase(),
      situacao: this.formulario.situacao,
      ocorridaEm: new Date(this.formulario.ocorridaEmLocal).toISOString(),
    }).subscribe({
      next: (r) => {
        this.aviso.set(r.status === 201 ? 'transacao criada' : 'transacao ja existia (idempotencia)');
        this.formulario.idExterno = '';
        this.carregar(this.pagina());
      },
      error: (e) => this.erro.set(detalheDoErro(e)),
    });
  }

  paginaAnterior(): void {
    if (this.pagina() > 0) this.carregar(this.pagina() - 1);
  }

  proximaPagina(): void {
    if ((this.pagina() + 1) * this.tamanho < this.total()) this.carregar(this.pagina() + 1);
  }
}
