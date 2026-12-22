import { CurrencyPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { SessaoService } from './sessao/sessao.service';

@Component({
  imports: [CurrencyPipe, RouterLink, RouterOutlet],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  private readonly sessao = inject(SessaoService);
  private readonly router = inject(Router);

  protected readonly usuario = this.sessao.usuario;

  protected sair(): void {
    this.sessao.encerrar();
    this.router.navigateByUrl('/');
  }
}
