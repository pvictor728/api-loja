export interface Produto {
  codigo: string;
  nome: string;
  preco: number;
  cnpjVendedor: string | null;
  nomeVendedor: string | null;
}
