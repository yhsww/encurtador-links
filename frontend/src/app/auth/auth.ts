import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { tap } from 'rxjs';

const API = 'http://localhost:8080';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);

  cadastrar(email: string, senha: string) {
    return this.http.post<void>(`${API}/usuarios`, { email, senha });
  }

  entrar(email: string, senha: string) {
    return this.http
      .post<{ token: string }>(`${API}/login`, { email, senha })
      .pipe(tap((resposta) => localStorage
      .setItem('token', resposta.token)));
  }

  token() {
    return localStorage.getItem('token');
  }

  sair() {
    localStorage.removeItem('token');
  }
}
