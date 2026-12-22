import { HttpClient } from '@angular/common/http';
import { HttpTestingController } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { BRUNO, configurar, iniciarSessao, problema, texto, token } from '../teste';
import { caminhoInterno } from './sessao.guard';
import { SessaoService } from './sessao.service';

const CHAVE = 'loja.sessao';

describe('sessão', () => {
  let http: HttpTestingController;

  beforeEach(() => (http = configurar()));
  afterEach(() => http.verify());

  describe('interceptor', () => {
    it('envia o token só para a API, e não no login', () => {
      iniciarSessao(http);
      const cliente = TestBed.inject(HttpClient);
      const cabecalho = (url: string) => {
        cliente.get(url).subscribe();
        return http.expectOne(url).request.headers.get('Authorization');
      };

      expect(cabecalho('/api/compras/1')).toBe('Bearer abc');
      for (const url of [
        '/api/login',
        '/apis/x',
        '//outro.exemplo/api/x',
        'https://outro.exemplo/api/x',
      ]) {
        expect(cabecalho(url), url).toBeNull();
      }
    });

    it('encerra a sessão e pede login quando a API recusa o token', async () => {
      const sessao = iniciarSessao(http);
      const harness = await RouterTestingHarness.create('/minhas-compras');
      http
        .expectOne('/api/compradores/00000000001/compras')
        .flush(...problema(401, 'Token inválido ou vencido'));
      await harness.fixture.whenStable();

      expect(sessao.ativa()).toBe(false);
      expect(sessionStorage.getItem(CHAVE)).toBeNull();
      expect(TestBed.inject(Router).url).toBe('/entrar?voltar=%2Fminhas-compras');
    });
  });

  describe('ao recarregar a página', () => {
    it('restaura a sessão se o token ainda vale', () => {
      sessionStorage.setItem(CHAVE, JSON.stringify(token()));
      const sessao = TestBed.inject(SessaoService);
      sessao.restaurar().subscribe();
      http.expectOne('/api/usuarios/eu').flush(BRUNO);

      expect(sessao.ativa()).toBe(true);
      expect(sessao.usuario()).toEqual(BRUNO);
    });

    it('limpa a sessão se o token venceu', () => {
      sessionStorage.setItem(CHAVE, JSON.stringify(token(-1)));
      const sessao = TestBed.inject(SessaoService);
      sessao.restaurar().subscribe();

      expect(sessao.ativa()).toBe(false);
      expect(sessionStorage.getItem(CHAVE)).toBeNull();
    });

    it('mantém o token salvo se a API estiver fora do ar', () => {
      sessionStorage.setItem(CHAVE, JSON.stringify(token()));
      const sessao = TestBed.inject(SessaoService);
      let concluiu = false;
      sessao.restaurar().subscribe({ complete: () => (concluiu = true) });
      http.expectOne('/api/usuarios/eu').flush('', { status: 502, statusText: 'Fora do ar' });

      expect(concluiu).toBe(true);
      expect(sessao.ativa()).toBe(false);
      expect(sessionStorage.getItem(CHAVE)).not.toBeNull();
    });
  });

  it('só volta para caminhos do próprio site', () => {
    expect(caminhoInterno('/comprar/CAFE-01')).toBe('/comprar/CAFE-01');
    for (const caminho of [
      undefined,
      '',
      'https://outro.exemplo',
      '//outro.exemplo',
      '/\\outro.exemplo',
      '/entrar?voltar=/',
    ]) {
      expect(caminhoInterno(caminho)).toBe('/');
    }
  });

  describe('tela de login', () => {
    it('volta à página pedida depois de entrar', async () => {
      const harness = await RouterTestingHarness.create('/minhas-compras');
      expect(TestBed.inject(Router).url).toBe('/entrar?voltar=%2Fminhas-compras');

      const tela = harness.routeNativeElement!.parentElement!;
      enviar(tela);
      await harness.fixture.whenStable();
      expect(tela.querySelector('button')!.disabled).toBe(true);

      const login = http.expectOne('/api/login');
      expect(login.request.body).toEqual({ email: 'bruno@teste.local', senha: 'senha-do-bruno' });
      login.flush(token());
      http.expectOne('/api/usuarios/eu').flush(BRUNO);
      await harness.fixture.whenStable();

      expect(TestBed.inject(Router).url).toBe('/minhas-compras');
      expect(sessionStorage.getItem(CHAVE)).not.toContain('senha');
      http.expectOne('/api/compradores/00000000001/compras').flush([]);
    });

    it('mostra a mensagem da API quando a senha está errada', async () => {
      const harness = await RouterTestingHarness.create('/entrar');
      const tela = harness.routeNativeElement!;
      enviar(tela);
      http.expectOne('/api/login').flush(...problema(401, 'E-mail ou senha incorretos'));
      await harness.fixture.whenStable();

      expect(texto(tela.querySelector('[role=alert]'))).toBe('E-mail ou senha incorretos');
      expect(tela.querySelector('button')!.disabled).toBe(false);
      expect(sessionStorage.getItem(CHAVE)).toBeNull();
    });

    function enviar(tela: Element): void {
      preencher(tela.querySelector('#email')!, 'bruno@teste.local');
      preencher(tela.querySelector('#senha')!, 'senha-do-bruno');
      tela.querySelector('button')!.click();
    }

    function preencher(campo: HTMLInputElement, valor: string): void {
      campo.value = valor;
      campo.dispatchEvent(new Event('input'));
    }
  });
});
