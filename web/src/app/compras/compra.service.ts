import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Compra, NovaCompra } from './compra';

@Injectable({ providedIn: 'root' })
export class CompraService {
  private readonly http = inject(HttpClient);

  comprar(dados: NovaCompra): Observable<Compra> {
    return this.http.post<Compra>('/api/compras', dados);
  }

  listar(cpf: string): Observable<Compra[]> {
    return this.http.get<Compra[]>(`/api/compradores/${cpf}/compras`);
  }
}
