import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from './auth';
import { Router } from '@angular/router';

@Component({
  selector: 'app-login',
  imports: [FormsModule],
  templateUrl: './login.html',
})
export class Login {

  private auth = inject(AuthService);
  private router = inject(Router);

  email = '';
  senha = '';
  mensagem = signal('');

  entrar() {
    this.auth.entrar(this.email, this.senha).subscribe({
      next: () => this.router.navigateByUrl('/links'),
      error: (erro: HttpErrorResponse) => this.mostrarErro(erro),
    });
  }

  cadastrar() {
    this.auth.cadastrar(this.email, this.senha).subscribe({
      next: () => this.mensagem.set('Conta criada. Agora clique em Entrar.'),
      error: (erro: HttpErrorResponse) => this.mostrarErro(erro),
    });
  }

  private mostrarErro(erro: HttpErrorResponse) {
    const mensagens: Record<number, string> = {
      400: 'Use um e-mail válido e uma senha de 8 a 72 caracteres.',
      401: 'E-mail ou senha incorretos.',
      409: 'Esse e-mail já tem conta.',
      429: 'Muitas tentativas. Espere um minuto.',
    };
    this.mensagem.set(mensagens[erro.status] ?? 'Não consegui falar com o servidor.');
  }
}
