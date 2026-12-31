import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

const API = 'http://localhost:8080';

export interface Link {
  codigo: string;
  urlCurta: string;
  urlOriginal: string;
}

@Injectable({ providedIn: 'root' })
export class LinkService {
  private http = inject(HttpClient);

  listar() {
    return this.http.get<Link[]>(`${API}/links`);
  }

  criar(url: string) {
    return this.http.post<void>(`${API}/links`, { url });
  }

  atualizar(codigo: string, url: string) {
    return this.http.put<void>(`${API}/links/${codigo}`, { url });
  }

  excluir(codigo: string) {
    return this.http.delete<void>(`${API}/links/${codigo}`);
  }

  estatisticas(codigo: string) {
    return this.http.get<{ codigo: string; cliques: number }>(`${API}/links/${codigo}/stats`);
  }
}
