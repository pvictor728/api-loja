import { HttpClient } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { catchError, map, Observable, of, switchMap, tap, throwError } from 'rxjs';
import { Usuario } from './usuario';

interface Token {
  token: string;
  expiraEm: string;
}

const CHAVE = 'loja.sessao';

@Injectable({ providedIn: 'root' })
export class SessaoService {
  private readonly http = inject(HttpClient);
  private readonly usuarioAtual = signal<Usuario | null>(null);
  private atual: Token | null = null;

  readonly usuario = this.usuarioAtual.asReadonly();

  entrar(email: string, senha: string): Observable<void> {
    return this.http.post<Token>('/api/login', { email, senha }).pipe(
      switchMap((token) => this.iniciar(token)),
      // sessionStorage: o token some ao fechar a aba.
      tap(() => sessionStorage.setItem(CHAVE, JSON.stringify(this.atual))),
    );
  }

  restaurar(): Observable<void> {
    const salvo = sessionStorage.getItem(CHAVE);
    if (!salvo) {
      return of(undefined);
    }
    // Se a API estiver fora do ar, o token continua salvo para a próxima tentativa.
    return this.iniciar(JSON.parse(salvo) as Token).pipe(catchError(() => of(undefined)));
  }

  atualizar(): Observable<void> {
    return this.http.get<Usuario>('/api/usuarios/eu').pipe(
      tap((usuario) => this.usuarioAtual.set(usuario)),
      map(() => undefined),
    );
  }

  ativa(): boolean {
    return this.token() !== null && this.usuarioAtual() !== null;
  }

  token(): string | null {
    if (this.atual && Date.parse(this.atual.expiraEm) <= Date.now()) {
      this.encerrar();
    }
    return this.atual?.token ?? null;
  }

  encerrar(): void {
    this.atual = null;
    this.usuarioAtual.set(null);
    sessionStorage.removeItem(CHAVE);
  }

  private iniciar(token: Token): Observable<void> {
    this.atual = token;
    if (!this.token()) {
      return of(undefined);
    }
    return this.atualizar().pipe(
      catchError((erro) => {
        this.atual = null;
        return throwError(() => erro);
      }),
    );
  }
}
