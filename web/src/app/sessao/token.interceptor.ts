import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { tap } from 'rxjs';
import { SessaoService } from './sessao.service';

export const tokenInterceptor: HttpInterceptorFn = (pedido, seguir) => {
  // O token só vai para a própria API.
  if (!pedido.url.startsWith('/api/') || pedido.url === '/api/login') {
    return seguir(pedido);
  }

  const sessao = inject(SessaoService);
  const router = inject(Router);
  const token = sessao.token();
  const comToken = token
    ? pedido.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : pedido;

  return seguir(comToken).pipe(
    tap({
      error: (erro) => {
        if (erro instanceof HttpErrorResponse && erro.status === 401) {
          sessao.encerrar();
          if (!router.url.startsWith('/entrar')) {
            router.navigate(['/entrar'], { queryParams: { voltar: router.url } });
          }
        }
      },
    }),
  );
};
