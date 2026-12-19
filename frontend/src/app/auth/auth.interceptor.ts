import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { environment } from '../../env/environment';
import { AuthService } from './auth.service';

// dodaje token uz svaki zahtev ka nasem beku
export const authInterceptor: HttpInterceptorFn = (req, next) => {
    const token = inject(AuthService).session()?.token;
    const isOurApi = req.url.startsWith(environment.apiHost) || req.url.startsWith('/api');

    if (!token || !isOurApi) {
        return next(req);
    }

    const authorizedReq = req.clone({
        setHeaders: { Authorization: `Bearer ${token}` },
    });
    return next(authorizedReq);
};