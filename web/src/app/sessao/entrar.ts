import { Component, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { mensagemDeErro } from '../erro';
import { caminhoInterno } from './sessao.guard';
import { SessaoService } from './sessao.service';

@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-entrar',
  templateUrl: './entrar.html',
})
export class Entrar {
  private readonly sessao = inject(SessaoService);
  private readonly router = inject(Router);

  readonly voltar = input<string>();

  protected readonly enviando = signal(false);
  protected readonly erro = signal('');
  protected readonly form = inject(NonNullableFormBuilder).group({
    email: ['', Validators.required],
    senha: ['', Validators.required],
  });

  protected entrar(): void {
    if (this.enviando()) {
      return;
    }
    if (this.form.invalid) {
      this.erro.set('Preencha o e-mail e a senha.');
      return;
    }
    this.erro.set('');
    this.enviando.set(true);
    const { email, senha } = this.form.getRawValue();
    this.sessao.entrar(email, senha).subscribe({
      next: () => this.router.navigateByUrl(caminhoInterno(this.voltar())),
      error: (erro) => {
        this.enviando.set(false);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível entrar. Tente de novo.'));
      },
    });
  }
}
