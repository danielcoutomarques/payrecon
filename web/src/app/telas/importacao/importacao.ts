import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ImportacaoServico } from '../../servicos/importacao-servico';
import { detalheDoErro } from '../../servicos/erro';
import { ResumoImportacao } from '../../modelos/importacao';

@Component({
  selector: 'app-importacao',
  imports: [FormsModule],
  templateUrl: './importacao.html',
})
export class Importacao {
  private readonly servico = inject(ImportacaoServico);

  readonly resumo = signal<ResumoImportacao | null>(null);
  readonly erro = signal<string | null>(null);
  readonly enviando = signal(false);
  readonly nomeArquivo = signal<string | null>(null);
  private arquivo: File | null = null;

  aoSelecionar(evento: Event): void {
    const alvo = evento.target as HTMLInputElement;
    this.arquivo = alvo.files?.[0] ?? null;
    this.nomeArquivo.set(this.arquivo?.name ?? null);
  }

  enviar(): void {
    this.erro.set(null);
    this.resumo.set(null);
    if (!this.arquivo) {
      this.erro.set('selecione um arquivo CSV');
      return;
    }
    this.enviando.set(true);
    this.servico.importar(this.arquivo).subscribe({
      next: (r) => { this.resumo.set(r); this.enviando.set(false); },
      error: (e) => { this.erro.set(detalheDoErro(e)); this.enviando.set(false); },
    });
  }
}
