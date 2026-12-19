import { HttpErrorResponse, HttpInterceptorFn, HttpRequest } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, switchMap, throwError } from 'rxjs';
import { environment } from '../../env/environment';
import { AuthService } from './auth.service';

//dodajem token uz svaki zahtev ka nasem beku, a kad istekne, obnovi ga i ponovi zahtev
export const authInterceptor: HttpInterceptorFn = (req, next) => {
    const authService = inject(AuthService);
    const session = authService.session();
    const isOurApi = req.url.startsWith(environment.apiHost) || req.url.startsWith('/api');
    const isAuthRequest = req.url.includes('/api/auth/');

    if (!session || !isOurApi || isAuthRequest) {
        return next(req);
    }

    return next(addToken(req, session.token)).pipe(
        catchError((error: HttpErrorResponse) => {
            // 401 znaci da je token istekao, ostale greske samo prosledjujem
            if (error.status !== 401) {
                return throwError(() => error);
            }
            return authService.refresh(session.refreshToken).pipe(
                switchMap((newSession) => next(addToken(req, newSession.token))),
            );
        }),
    );
};

function addToken(req: HttpRequest<unknown>, token: string): HttpRequest<unknown> {
    return req.clone({ setHeaders: { Authorization: `Bearer ${token}` } });
}