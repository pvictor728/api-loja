import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { SessaoService } from './sessao.service';

export const sessaoGuard: CanActivateFn = (_rota, destino) => {
  if (inject(SessaoService).ativa()) {
    return true;
  }
  return inject(Router).createUrlTree(['/entrar'], { queryParams: { voltar: destino.url } });
};

// Só aceita caminho do próprio site, para o link de login não levar a outro endereço.
export function caminhoInterno(caminho: string | undefined): string {
  return caminho && /^\/(?![/\\]|entrar\b)/.test(caminho) ? caminho : '/';
}
