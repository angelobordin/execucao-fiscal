import { Routes } from '@angular/router';
import { ExecucaoLista } from './execucoes/lista/execucao-lista';
import { ExecucaoForm } from './execucoes/form/execucao-form';

export const routes: Routes = [
  { path: '', component: ExecucaoLista },
  { path: 'nova', component: ExecucaoForm },
  { path: ':id/editar', component: ExecucaoForm },
  { path: '**', redirectTo: '' },
];
