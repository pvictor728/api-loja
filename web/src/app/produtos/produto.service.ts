import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Produto } from './produto';

@Injectable({ providedIn: 'root' })
export class ProdutoService {
  private readonly http = inject(HttpClient);

  listar(nome: string): Observable<Produto[]> {
    return this.http.get<Produto[]>('/api/produtos', { params: nome ? { nome } : {} });
  }

  buscar(codigo: string): Observable<Produto> {
    return this.http.get<Produto>(`/api/produtos/${encodeURIComponent(codigo)}`);
  }
}
