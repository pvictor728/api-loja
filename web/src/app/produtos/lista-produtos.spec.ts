import { registerLocaleData } from '@angular/common';
import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
  TestRequest,
} from '@angular/common/http/testing';
import localePt from '@angular/common/locales/pt';
import { LOCALE_ID } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { ListaProdutos } from './lista-produtos';
import { Produto } from './produto';

registerLocaleData(localePt);

const CAFE: Produto = {
  codigo: 'CAFE-01',
  nome: 'Café 500 g',
  preco: 1018.9,
  cnpjVendedor: '00000000000100',
  nomeVendedor: 'Loja do Centro',
};
const ANTIGO: Produto = {
  codigo: 'ANTIGO-01',
  nome: 'Achocolatado',
  preco: 7,
  cnpjVendedor: null,
  nomeVendedor: null,
};

describe('ListaProdutos', () => {
  let fixture: ComponentFixture<ListaProdutos>;
  let http: HttpTestingController;
  let tela: HTMLElement;

  beforeEach(() => {
    vi.useFakeTimers();
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        { provide: LOCALE_ID, useValue: 'pt-BR' },
      ],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(ListaProdutos);
    tela = fixture.nativeElement;
    fixture.detectChanges();
  });

  afterEach(() => {
    http.verify();
    vi.useRealTimers();
  });

  it('mostra nome, preço e vendedor', () => {
    expect(texto()).toContain('Carregando');

    responder([ANTIGO, CAFE]);

    const itens = [...tela.querySelectorAll('li')].map((li) =>
      [...li.querySelectorAll('h2, p, a')].map((parte) => limpar(parte.textContent)),
    );
    expect(itens).toEqual([
      ['Achocolatado', 'R$ 7,00'],
      ['Café 500 g', 'Vendido por Loja do Centro', 'R$ 1.018,90', 'Comprar'],
    ]);
    expect(tela.querySelector('li a')?.getAttribute('href')).toBe('/comprar/CAFE-01');
    expect(texto()).not.toContain('Carregando');
  });

  it('avisa quando não há produtos', () => {
    responder([]);
    expect(texto()).toContain('Nenhum produto cadastrado.');

    digitar('arroz');
    vi.advanceTimersByTime(300);
    responder([]);
    expect(texto()).toContain('Nenhum produto encontrado para “arroz”.');
  });

  it('permite tentar de novo depois de um erro', () => {
    pedido().flush('falha', { status: 500, statusText: 'Erro' });
    fixture.detectChanges();
    expect(texto()).toContain('Não foi possível carregar os produtos.');

    tela.querySelector('button')!.click();
    responder([CAFE]);

    expect(texto()).toContain('Café 500 g');
    expect(texto()).not.toContain('Não foi possível');
  });

  it('espera a digitação e cancela a busca anterior', () => {
    responder([CAFE]);

    digitar('c');
    vi.advanceTimersByTime(299);
    digitar('ca');
    vi.advanceTimersByTime(299);
    http.expectNone(() => true);

    vi.advanceTimersByTime(1);
    const primeira = pedido();
    expect(primeira.request.params.get('nome')).toBe('ca');

    digitar('caf');
    vi.advanceTimersByTime(300);
    const segunda = pedido();
    expect(primeira.cancelled).toBe(true);
    expect(segunda.request.params.get('nome')).toBe('caf');
  });

  function digitar(valor: string): void {
    const campo = tela.querySelector('input')!;
    campo.value = valor;
    campo.dispatchEvent(new Event('input'));
  }

  function pedido(): TestRequest {
    return http.expectOne((r) => r.url === '/api/produtos');
  }

  function responder(produtos: Produto[]): void {
    pedido().flush(produtos);
    fixture.detectChanges();
  }

  function texto(): string {
    return limpar(tela.textContent);
  }

  function limpar(valor: string | null): string {
    return (valor ?? '').replace(/\s+/g, ' ').trim();
  }
});
