import { HttpErrorResponse } from '@angular/common/http';

export function mensagemDeErro(erro: unknown, padrao: string): string {
  const detalhe = erro instanceof HttpErrorResponse ? erro.error?.detail : undefined;
  return typeof detalhe === 'string' ? detalhe : padrao;
}
