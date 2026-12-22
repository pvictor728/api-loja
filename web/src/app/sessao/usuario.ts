export interface Usuario {
  email: string;
  papel: 'ADMIN' | 'COMPRADOR';
  cpf: string | null;
  nome: string | null;
  saldo: number | null;
}
