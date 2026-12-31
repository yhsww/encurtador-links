import { Routes } from '@angular/router';
import { Links } from './links/links';
import { Login } from './auth/login';
import { logadoGuard } from './auth/sessao';

export const routes: Routes = [
  { path: '', component: Login },
  { path: 'links', component: Links, canActivate: [logadoGuard] },
];
