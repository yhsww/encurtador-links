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
  editando = signal('');
  novaUrl = '';
  copiado = signal('');
  cliques = signal<Record<string, number>>({});

  constructor() {
    this.carregar();
  }

  carregar() {
    this.service.listar().subscribe({
      next: (lista) => this.links.set(lista),
      error: () => this.mensagem.set('Não consegui carregar os links.'),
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

  editar(link: Link) {
    this.editando.set(link.codigo);
    this.novaUrl = link.urlOriginal;
  }

  salvar(codigo: string) {
    this.service.atualizar(codigo, this.novaUrl).subscribe({
      next: () => {
        this.editando.set('');
        this.mensagem.set('');
        this.carregar();
      },
      error: (erro: HttpErrorResponse) => this.mostrarErro(erro),
    });
  }

  excluir(codigo: string) {
    if (!confirm('Tem certeza que deseja excluir este link? Não dá para desfazer.')) {
      return;
    }

    this.service.excluir(codigo).subscribe({
      next: () => this.carregar(),
      error: () => this.mensagem.set('Não foi possível excluir o link.'),
    });
  }

  verCliques(codigo: string) {
    this.service.estatisticas(codigo).subscribe({
      next: (dados) => this.cliques.update((atual) => ({ ...atual, [codigo]: dados.cliques })),
      error: () => this.mensagem.set('Não foi possível buscar os cliques.'),
    });
  }

  copiar(link: Link) {
    navigator.clipboard.writeText(link.urlCurta).then(() => this.copiado.set(link.codigo));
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
    this.mensagem.set(mensagens[erro.status] ?? 'Não foi possível salvar o link.');
  }
}
