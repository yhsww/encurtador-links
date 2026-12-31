import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth';

export const tokenInterceptor:
HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const token = auth.token();

  if (!token || !req.url.includes('/links')) { return next(req); }

  const comToken = req.clone({ setHeaders: { Authorization: `Bearer ${token}` } });

    return next(comToken).pipe(
      catchError((erro: HttpErrorResponse) => {
        if (erro.status === 401) {
          auth.sair();
          router.navigateByUrl('/');
        }
        return throwError(() => erro);
      }),
    );
  };

  export const logadoGuard: CanActivateFn = () =>
        inject(AuthService).token() ? true : inject(Router).parseUrl('/');
