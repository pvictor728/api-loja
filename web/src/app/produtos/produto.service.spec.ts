import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ProdutoService } from './produto.service';

describe('ProdutoService', () => {
  let service: ProdutoService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ProdutoService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('lista todos os produtos', () => {
    service.listar('').subscribe();

    expect(http.expectOne('/api/produtos').request.method).toBe('GET');
  });

  it('envia o nome buscado', () => {
    service.listar('café & chá').subscribe();

    const pedido = http.expectOne((r) => r.url === '/api/produtos');
    expect(pedido.request.params.get('nome')).toBe('café & chá');
    expect(pedido.request.urlWithParams).toBe('/api/produtos?nome=caf%C3%A9%20%26%20ch%C3%A1');
  });
});
