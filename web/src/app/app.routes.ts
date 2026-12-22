import { Routes } from '@angular/router';
import { Comprar } from './compras/comprar';
import { MinhasCompras } from './compras/minhas-compras';
import { ListaProdutos } from './produtos/lista-produtos';
import { Entrar } from './sessao/entrar';
import { sessaoGuard } from './sessao/sessao.guard';

export const routes: Routes = [
  { path: '', title: 'Loja', component: ListaProdutos },
  { path: 'entrar', title: 'Entrar | Loja', component: Entrar },
  {
    path: 'comprar/:codigo',
    title: 'Comprar | Loja',
    component: Comprar,
    canActivate: [sessaoGuard],
  },
  {
    path: 'minhas-compras',
    title: 'Minhas compras | Loja',
    component: MinhasCompras,
    canActivate: [sessaoGuard],
  },
  { path: '**', redirectTo: '' },
];
