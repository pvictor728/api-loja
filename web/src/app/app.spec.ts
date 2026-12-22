import { HttpTestingController } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { App } from './app';
import { ADMIN, BRUNO, configurar, iniciarSessao, texto } from './teste';

describe('App', () => {
  let http: HttpTestingController;

  beforeEach(() => (http = configurar()));

  it('mostra Entrar sem login, e nome e saldo com login', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const nav = fixture.nativeElement.querySelector('nav');
    expect(texto(nav)).toBe('Entrar');

    const sessao = iniciarSessao(http, BRUNO);
    await fixture.whenStable();
    expect(texto(nav)).toBe('Minhas compras Bruno Lima Saldo: R$ 100,00Sair');

    nav.querySelector('button').click();
    await fixture.whenStable();
    expect(texto(nav)).toBe('Entrar');
    expect(sessao.ativa()).toBe(false);
  });

  it('não mostra compras nem saldo ao administrador', async () => {
    iniciarSessao(http, ADMIN);
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();

    expect(texto(fixture.nativeElement.querySelector('nav'))).toBe('admin@teste.local Sair');
  });
});
