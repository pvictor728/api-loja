import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { BehaviorSubject, catchError, map, Observable, of, startWith, switchMap } from 'rxjs';
import { SessaoService } from '../sessao/sessao.service';
import { Compra, FORMAS, STATUS } from './compra';
import { CompraService } from './compra.service';

type Estado =
  { situacao: 'carregando' } | { situacao: 'erro' } | { situacao: 'pronto'; compras: Compra[] };

const CARREGANDO: Estado = { situacao: 'carregando' };

@Component({
  imports: [CurrencyPipe, DatePipe, RouterLink],
  selector: 'app-minhas-compras',
  styleUrl: './minhas-compras.css',
  templateUrl: './minhas-compras.html',
})
export class MinhasCompras {
  private readonly service = inject(CompraService);
  private readonly tentativa = new BehaviorSubject<void>(undefined);

  protected readonly cpf = inject(SessaoService).usuario()?.cpf;
  protected readonly formas = FORMAS;
  protected readonly status = STATUS;

  protected readonly estado = toSignal(this.tentativa.pipe(switchMap(() => this.carregar())), {
    initialValue: CARREGANDO,
  });

  protected tentarDeNovo(): void {
    this.tentativa.next();
  }

  private carregar(): Observable<Estado> {
    if (!this.cpf) {
      return of({ situacao: 'pronto', compras: [] });
    }
    return this.service.listar(this.cpf).pipe(
      map((compras): Estado => ({ situacao: 'pronto', compras })),
      catchError(() => of<Estado>({ situacao: 'erro' })),
      startWith(CARREGANDO),
    );
  }
}
