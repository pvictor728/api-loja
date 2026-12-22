import { CurrencyPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import {
  BehaviorSubject,
  catchError,
  combineLatest,
  debounceTime,
  distinctUntilChanged,
  map,
  Observable,
  of,
  startWith,
  Subject,
  switchMap,
} from 'rxjs';
import { Produto } from './produto';
import { ProdutoService } from './produto.service';

type Estado =
  | { situacao: 'carregando' }
  | { situacao: 'erro' }
  | { situacao: 'pronto'; produtos: Produto[]; nome: string };

const CARREGANDO: Estado = { situacao: 'carregando' };

@Component({
  imports: [CurrencyPipe, RouterLink],
  selector: 'app-lista-produtos',
  styleUrl: './lista-produtos.css',
  templateUrl: './lista-produtos.html',
})
export class ListaProdutos {
  private readonly service = inject(ProdutoService);
  private readonly digitado = new Subject<string>();
  private readonly tentativa = new BehaviorSubject<void>(undefined);

  private readonly nome = this.digitado.pipe(
    debounceTime(300),
    map((texto) => texto.trim()),
    startWith(''),
    distinctUntilChanged(),
  );

  protected readonly estado = toSignal(
    combineLatest([this.nome, this.tentativa]).pipe(switchMap(([nome]) => this.carregar(nome))),
    { initialValue: CARREGANDO },
  );

  protected buscar(texto: string): void {
    this.digitado.next(texto);
  }

  protected tentarDeNovo(): void {
    this.tentativa.next();
  }

  private carregar(nome: string): Observable<Estado> {
    return this.service.listar(nome).pipe(
      map((produtos): Estado => ({ situacao: 'pronto', produtos, nome })),
      catchError(() => of<Estado>({ situacao: 'erro' })),
      startWith(CARREGANDO),
    );
  }
}
