import { Routes } from '@angular/router';
import { Conciliacoes } from './telas/conciliacoes/conciliacoes';
import { ConciliacaoDetalhe } from './telas/conciliacao-detalhe/conciliacao-detalhe';
import { Transacoes } from './telas/transacoes/transacoes';
import { Importacao } from './telas/importacao/importacao';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'conciliacoes' },
  { path: 'conciliacoes', component: Conciliacoes },
  { path: 'conciliacoes/:id', component: ConciliacaoDetalhe },
  { path: 'transacoes', component: Transacoes },
  { path: 'importacao', component: Importacao },
  { path: '**', redirectTo: 'conciliacoes' },
];
