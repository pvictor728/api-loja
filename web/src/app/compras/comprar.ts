import { CurrencyPipe, DatePipe, formatDate } from '@angular/common';
import { Component, computed, inject, input, signal } from '@angular/core';
import { takeUntilDestroyed, toObservable, toSignal } from '@angular/core/rxjs-interop';
import {
  AbstractControl,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { RouterLink } from '@angular/router';
import { catchError, map, Observable, of, startWith, switchMap } from 'rxjs';
import { mensagemDeErro } from '../erro';
import { Produto } from '../produtos/produto';
import { ProdutoService } from '../produtos/produto.service';
import { SessaoService } from '../sessao/sessao.service';
import { Compra, FormaPagamento, FORMAS, STATUS } from './compra';
import { CompraService } from './compra.service';

type Estado =
  | { situacao: 'carregando' }
  | { situacao: 'erro'; mensagem: string }
  | { situacao: 'pronto'; produto: Produto };

const CARREGANDO: Estado = { situacao: 'carregando' };

const hoje = () => formatDate(new Date(), 'yyyy-MM-dd', 'en-US');

function naoVencido(campo: AbstractControl<string>): ValidationErrors | null {
  return campo.value && campo.value < hoje() ? { vencido: true } : null;
}

@Component({
  imports: [CurrencyPipe, DatePipe, ReactiveFormsModule, RouterLink],
  selector: 'app-comprar',
  styleUrl: './comprar.css',
  templateUrl: './comprar.html',
})
export class Comprar {
  private readonly produtos = inject(ProdutoService);
  private readonly compras = inject(CompraService);
  private readonly sessao = inject(SessaoService);

  readonly codigo = input.required<string>();

  protected readonly usuario = this.sessao.usuario;
  protected readonly formas = FORMAS;
  protected readonly opcoes = Object.keys(FORMAS) as FormaPagamento[];
  protected readonly status = STATUS;
  protected readonly hoje = hoje();

  protected readonly estado = toSignal(
    toObservable(this.codigo).pipe(switchMap((codigo) => this.carregar(codigo))),
    { initialValue: CARREGANDO },
  );

  protected readonly form = inject(NonNullableFormBuilder).group({
    quantidade: [1, [Validators.required, Validators.min(1), Validators.pattern(/^\d+$/)]],
    formaPagamento: ['PIX' as FormaPagamento],
    vencimentoBoleto: [{ value: '', disabled: true }, [Validators.required, naoVencido]],
  });
  protected readonly enviando = signal(false);
  protected readonly erro = signal('');
  protected readonly compra = signal<Compra | null>(null);

  private readonly quantidade = toSignal(this.form.controls.quantidade.valueChanges, {
    initialValue: 1,
  });
  protected readonly valorProdutos = computed(() => {
    const atual = this.estado();
    return atual.situacao === 'pronto' ? atual.produto.preco * (this.quantidade() ?? 0) : 0;
  });

  constructor() {
    const { formaPagamento, vencimentoBoleto } = this.form.controls;
    formaPagamento.valueChanges.pipe(takeUntilDestroyed()).subscribe((forma) => {
      if (forma === 'BOLETO') {
        vencimentoBoleto.enable();
      } else {
        vencimentoBoleto.disable();
      }
    });
  }

  protected comprar(produto: Produto): void {
    const cpf = this.usuario()?.cpf;
    if (this.enviando() || !cpf || !produto.cnpjVendedor) {
      return;
    }
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.erro.set('');
    this.enviando.set(true);
    const { quantidade, ...pagamento } = this.form.value;
    this.compras
      .comprar({
        cpfComprador: cpf,
        cnpjVendedor: produto.cnpjVendedor,
        formaPagamento: pagamento.formaPagamento!,
        vencimentoBoleto: pagamento.vencimentoBoleto,
        itens: [{ codigoProduto: produto.codigo, quantidade: quantidade! }],
      })
      .subscribe({
        next: (compra) => {
          this.compra.set(compra);
          this.sessao.atualizar().subscribe({ error: () => undefined });
        },
        error: (erro) => {
          this.enviando.set(false);
          // Sem resposta da API, a compra pode ter sido registrada.
          this.erro.set(
            mensagemDeErro(
              erro,
              'Não foi possível confirmar a compra. Confira em Minhas compras antes de tentar de novo.',
            ),
          );
        },
      });
  }

  private carregar(codigo: string): Observable<Estado> {
    return this.produtos.buscar(codigo).pipe(
      map((produto): Estado => ({ situacao: 'pronto', produto })),
      catchError((erro) =>
        of<Estado>({
          situacao: 'erro',
          mensagem: mensagemDeErro(erro, 'Não foi possível carregar o produto.'),
        }),
      ),
      startWith(CARREGANDO),
    );
  }
}
