import { formatDate } from '@angular/common';
import { HttpTestingController } from '@angular/common/http/testing';
import { RouterTestingHarness } from '@angular/router/testing';
import { ADMIN, BRUNO, configurar, iniciarSessao, problema, texto } from '../teste';
import { SessaoService } from '../sessao/sessao.service';
import { Compra } from './compra';

const CAFE = {
  codigo: 'CAFE-01',
  nome: 'Café 500 g',
  preco: 18.9,
  cnpjVendedor: '00000000000100',
  nomeVendedor: 'Loja do Centro',
};
const COMPRA: Compra = {
  id: 1,
  nomeVendedor: 'Loja do Centro',
  formaPagamento: 'BOLETO',
  status: 'PAGA',
  valorProdutos: 37.8,
  taxa: 3,
  total: 40.8,
  vencimentoBoleto: '2030-01-31',
  criadaEm: '2026-12-22T15:00:00Z',
  itens: [
    { codigoProduto: 'CAFE-01', nomeProduto: 'Café 500 g', quantidade: 2, precoUnitario: 18.9 },
  ],
};

describe('Comprar', () => {
  let http: HttpTestingController;
  let sessao: SessaoService;
  let harness: RouterTestingHarness;
  let tela: Element;

  beforeEach(() => (http = configurar()));
  afterEach(() => http.verify());

  it('compra, mostra o resumo da API e atualiza o saldo', async () => {
    await abrir();
    await preencher('#quantidade', '2');
    expect(texto(tela)).toContain('Produtos: R$ 37,80');
    expect(tela.querySelector('#vencimento')).toBeNull();

    tela.querySelectorAll<HTMLInputElement>('[type=radio]')[1].click();
    await harness.fixture.whenStable();
    await preencher('#vencimento', '2030-01-31');
    await confirmar();
    expect(botao().disabled).toBe(true);
    botao().click();

    const pedido = http.expectOne('/api/compras');
    expect(pedido.request.body).toEqual({
      cpfComprador: '00000000001',
      cnpjVendedor: '00000000000100',
      formaPagamento: 'BOLETO',
      vencimentoBoleto: '2030-01-31',
      itens: [{ codigoProduto: 'CAFE-01', quantidade: 2 }],
    });
    pedido.flush(COMPRA);
    http.expectOne('/api/usuarios/eu').flush({ ...BRUNO, saldo: 59.2 });
    await harness.fixture.whenStable();

    for (const parte of ['Compra registrada', 'TotalR$ 40,80', '31/01/2030', 'StatusPaga']) {
      expect(texto(tela)).toContain(parte);
    }
    expect(sessao.usuario()?.saldo).toBe(59.2);
  });

  it('mostra a mensagem da API quando falta saldo', async () => {
    await abrir();
    await confirmar();
    const pedido = http.expectOne('/api/compras');
    expect(pedido.request.body.formaPagamento).toBe('PIX');
    expect(JSON.parse(JSON.stringify(pedido.request.body))).not.toHaveProperty('vencimentoBoleto');
    pedido.flush(...problema(422, 'Saldo insuficiente'));
    await harness.fixture.whenStable();

    expect(texto(tela.querySelector('.erro'))).toBe('Saldo insuficiente');
    expect(botao().disabled).toBe(false);
  });

  it('avisa para conferir as compras quando a API não responde', async () => {
    await abrir();
    await confirmar();
    http.expectOne('/api/compras').error(new ProgressEvent('error'));
    await harness.fixture.whenStable();

    expect(texto(tela.querySelector('.erro'))).toContain('Confira em Minhas compras');
  });

  it('não envia quantidade nem vencimento inválidos', async () => {
    await abrir();
    for (const quantidade of ['', '0', '1.5']) {
      await preencher('#quantidade', quantidade);
      await confirmar();
      expect(texto(tela)).toContain('Informe um número inteiro');
    }
    await preencher('#quantidade', '1');
    tela.querySelectorAll<HTMLInputElement>('[type=radio]')[1].click();
    await harness.fixture.whenStable();
    const ontem = new Date();
    ontem.setDate(ontem.getDate() - 1);
    for (const vencimento of ['', formatDate(ontem, 'yyyy-MM-dd', 'en-US')]) {
      await preencher('#vencimento', vencimento);
      await confirmar();
      expect(texto(tela)).toContain('Informe uma data a partir de hoje');
    }
    http.expectNone('/api/compras');
  });

  it('não oferece compra ao administrador', async () => {
    await abrir(ADMIN);

    expect(texto(tela)).toContain('A conta de administrador não faz compras');
    expect(tela.querySelector('form')).toBeNull();
  });

  it('mostra a mensagem da API quando o produto não existe', async () => {
    sessao = iniciarSessao(http);
    harness = await RouterTestingHarness.create('/comprar/NADA');
    http.expectOne('/api/produtos/NADA').flush(...problema(404, 'Produto NADA não encontrado'));
    await harness.fixture.whenStable();

    expect(texto(harness.fixture.nativeElement)).toContain('Produto NADA não encontrado');
  });

  async function abrir(usuario = BRUNO): Promise<void> {
    sessao = iniciarSessao(http, usuario);
    harness = await RouterTestingHarness.create('/comprar/CAFE-01');
    http.expectOne('/api/produtos/CAFE-01').flush(CAFE);
    await harness.fixture.whenStable();
    tela = harness.fixture.nativeElement;
  }

  function botao(): HTMLButtonElement {
    return tela.querySelector('button')!;
  }

  async function confirmar(): Promise<void> {
    botao().click();
    await harness.fixture.whenStable();
  }

  async function preencher(seletor: string, valor: string): Promise<void> {
    const campo = tela.querySelector<HTMLInputElement>(seletor)!;
    campo.value = valor;
    campo.dispatchEvent(new Event('input'));
    await harness.fixture.whenStable();
  }
});

describe('MinhasCompras', () => {
  let http: HttpTestingController;
  let harness: RouterTestingHarness;
  const url = '/api/compradores/00000000001/compras';

  beforeEach(async () => {
    http = configurar();
    iniciarSessao(http);
    harness = await RouterTestingHarness.create('/minhas-compras');
  });
  afterEach(() => http.verify());

  it('mostra data, itens, pagamento, status e total', async () => {
    const tela = harness.fixture.nativeElement;
    expect(texto(tela)).toContain('Carregando compras');
    http.expectOne(url).flush([COMPRA, { ...COMPRA, id: 2, status: 'PENDENTE' }]);
    await harness.fixture.whenStable();

    const itens = [...tela.querySelectorAll('li')].map(texto);
    for (const parte of ['22/12/2026', '2 × Café 500 g', 'Boleto', 'R$ 40,80', 'Paga']) {
      expect(itens[0]).toContain(parte);
    }
    expect(itens[1]).toContain('Pendente');
  });

  it('avisa quando não há compras', async () => {
    http.expectOne(url).flush([]);
    await harness.fixture.whenStable();

    expect(texto(harness.fixture.nativeElement)).toContain('Você ainda não fez compras.');
  });

  it('permite tentar de novo depois de um erro', async () => {
    http.expectOne(url).flush('', { status: 500, statusText: 'Erro' });
    await harness.fixture.whenStable();
    harness.fixture.nativeElement.querySelector('button').click();
    http.expectOne(url).flush([COMPRA]);
    await harness.fixture.whenStable();

    expect(texto(harness.fixture.nativeElement)).toContain('Café 500 g');
  });
});
