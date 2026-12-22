import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { routes } from './app.routes';
import { ListaProdutos } from './produtos/lista-produtos';

describe('rotas', () => {
  it('abre a lista de produtos na página inicial', async () => {
    TestBed.configureTestingModule({
      providers: [provideRouter(routes), provideHttpClient(), provideHttpClientTesting()],
    });

    const harness = await RouterTestingHarness.create();

    expect(await harness.navigateByUrl('/')).toBeInstanceOf(ListaProdutos);
  });
});
