export type FormaPagamento = 'PIX' | 'BOLETO' | 'DEBITO' | 'CREDITO';

export interface NovaCompra {
  cpfComprador: string;
  cnpjVendedor: string;
  formaPagamento: FormaPagamento;
  vencimentoBoleto?: string;
  itens: { codigoProduto: string; quantidade: number }[];
}

export interface Compra {
  id: number;
  nomeVendedor: string;
  formaPagamento: FormaPagamento;
  status: 'PAGA' | 'PENDENTE';
  valorProdutos: number;
  taxa: number;
  total: number;
  vencimentoBoleto: string | null;
  criadaEm: string;
  itens: {
    codigoProduto: string;
    nomeProduto: string;
    quantidade: number;
    precoUnitario: number;
  }[];
}

export const FORMAS: Record<FormaPagamento, { nome: string; descricao: string }> = {
  PIX: { nome: 'Pix', descricao: 'Sem taxa.' },
  BOLETO: { nome: 'Boleto', descricao: 'Taxa de R$ 3,00.' },
  DEBITO: { nome: 'Débito', descricao: 'Taxa de 2%.' },
  CREDITO: { nome: 'Crédito', descricao: 'Taxa de 2%. Fica pendente e não usa o saldo.' },
};

export const STATUS: Record<Compra['status'], string> = { PAGA: 'Paga', PENDENTE: 'Pendente' };
