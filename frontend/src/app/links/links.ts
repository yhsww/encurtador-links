import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../auth/auth';
import { Link, LinkService } from './link';

@Component({
  selector: 'app-links',
  imports: [FormsModule],
  templateUrl: './links.html',
})
export class Links {
  private service = inject(LinkService);
  private auth = inject(AuthService);
  private router = inject(Router);

  url = '';
  links = signal<Link[]>([]);
  mensagem = signal('');

  constructor() {
    this.carregar();
  }

  carregar() {
    this.service.listar().subscribe({
      next: (lista) => this.links.set(lista),
      error: () => this.mensagem.set('Os links não puderam ser carregados.'),
    });
  }

  criar() {
    this.service.criar(this.url).subscribe({
      next: () => {
        this.url = '';
        this.mensagem.set('');
        this.carregar();
      },
      error: (erro: HttpErrorResponse) => this.mostrarErro(erro),
    });
  }

  sair() {
    this.auth.sair();
    this.router.navigateByUrl('/');
  }

  private mostrarErro(erro: HttpErrorResponse) {
    const mensagens: Record<number, string> = {
      400: 'Digite um link que comece com http:// ou https://.',
      429: 'Muitas tentativas. Espere um minuto.',
    };
    this.mensagem.set(mensagens[erro.status] ?? 'O link não pôde ser criado.');
  }
}
