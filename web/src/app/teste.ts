import { registerLocaleData } from '@angular/common';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import localePt from '@angular/common/locales/pt';
import { LOCALE_ID } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { routes } from './app.routes';
import { SessaoService } from './sessao/sessao.service';
import { tokenInterceptor } from './sessao/token.interceptor';
import { Usuario } from './sessao/usuario';

registerLocaleData(localePt);

export const BRUNO: Usuario = {
  email: 'bruno@teste.local',
  papel: 'COMPRADOR',
  cpf: '00000000001',
  nome: 'Bruno Lima',
  saldo: 100,
};
export const ADMIN: Usuario = {
  email: 'admin@teste.local',
  papel: 'ADMIN',
  cpf: null,
  nome: null,
  saldo: null,
};

export function configurar(): HttpTestingController {
  sessionStorage.clear();
  TestBed.configureTestingModule({
    providers: [
      provideRouter(routes, withComponentInputBinding()),
      provideHttpClient(withInterceptors([tokenInterceptor])),
      provideHttpClientTesting(),
      { provide: LOCALE_ID, useValue: 'pt-BR' },
    ],
  });
  return TestBed.inject(HttpTestingController);
}

export function token(minutos = 60) {
  return { token: 'abc', expiraEm: new Date(Date.now() + minutos * 60_000).toISOString() };
}

export function iniciarSessao(http: HttpTestingController, usuario = BRUNO): SessaoService {
  const sessao = TestBed.inject(SessaoService);
  sessao.entrar(usuario.email, 'senha').subscribe();
  http.expectOne('/api/login').flush(token());
  http.expectOne('/api/usuarios/eu').flush(usuario);
  return sessao;
}

export function problema(status: number, detail: string): [object, object] {
  return [
    { status, detail },
    { status, statusText: 'Erro' },
  ];
}

export function texto(elemento: Element | null): string {
  return (elemento?.textContent ?? '').replace(/\s+/g, ' ').trim();
}
