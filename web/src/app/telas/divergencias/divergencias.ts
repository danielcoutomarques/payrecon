import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DivergenciaServico } from '../../servicos/divergencia-servico';
import { detalheDoErro } from '../../servicos/erro';
import { ResumoDivergencias } from '../../modelos/divergencia';

/**
 * Relatorio agregado: soma as divergencias de todas as execucoes.
 * O filtro de datas recorta pelas execucoes cuja janela cai no intervalo.
 */
@Component({
  selector: 'app-divergencias',
  imports: [FormsModule],
  templateUrl: './divergencias.html',
})
export class Divergencias {
  private readonly servico = inject(DivergenciaServico);

  readonly resumo = signal<ResumoDivergencias | null>(null);
  readonly carregando = signal(false);
  readonly erro = signal<string | null>(null);

  inicioLocal = '';
  fimLocal = '';

  constructor() {
    this.carregar();
  }

  carregar(): void {
    this.carregando.set(true);
    this.erro.set(null);

    // Data local do input vira ISO com fuso; vazio continua vazio.
    const inicio = this.inicioLocal ? new Date(this.inicioLocal).toISOString() : undefined;
    const fim = this.fimLocal ? new Date(this.fimLocal).toISOString() : undefined;

    this.servico.resumo(inicio, fim).subscribe({
      next: (r) => { this.resumo.set(r); this.carregando.set(false); },
      error: (e) => { this.erro.set(detalheDoErro(e)); this.carregando.set(false); },
    });
  }

  limpar(): void {
    this.inicioLocal = '';
    this.fimLocal = '';
    this.carregar();
  }
}
