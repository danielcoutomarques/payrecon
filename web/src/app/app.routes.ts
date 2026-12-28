import { Routes } from '@angular/router';
import { Conciliacoes } from './telas/conciliacoes/conciliacoes';
import { Divergencias } from './telas/divergencias/divergencias';
import { ConciliacaoDetalhe } from './telas/conciliacao-detalhe/conciliacao-detalhe';
import { Transacoes } from './telas/transacoes/transacoes';
import { Importacao } from './telas/importacao/importacao';
import { TransacoesInternas } from './telas/transacoes-internas/transacoes-internas';
import { TransacaoDetalhe } from './telas/transacao-detalhe/transacao-detalhe';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'conciliacoes' },
  { path: 'conciliacoes', component: Conciliacoes },
  { path: 'conciliacoes/:id', component: ConciliacaoDetalhe },
  { path: 'divergencias', component: Divergencias },
  { path: 'transacoes', component: Transacoes },
  { path: 'transacoes-internas', component: TransacoesInternas },
  { path: 'transacoes/:id', component: TransacaoDetalhe },
  { path: 'importacao', component: Importacao },
  { path: '**', redirectTo: 'conciliacoes' },
];
