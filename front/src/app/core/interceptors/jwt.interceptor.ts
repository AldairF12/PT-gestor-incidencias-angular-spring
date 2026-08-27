import { HttpInterceptorFn, HttpRequest, HttpHandlerFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthStateService } from '../services/auth-state.service';

/**
 * Interceptor HTTP funcional (Angular 17+).
 * Agrega automáticamente el header Authorization: Bearer <token>
 * a todas las peticiones que no sean al endpoint de login.
 */
export const jwtInterceptor: HttpInterceptorFn = (
  req: HttpRequest<unknown>,
  next: HttpHandlerFn
) => {
  const authState = inject(AuthStateService);
  const token = authState.getToken();

  // No agregar token en el endpoint de autenticación
  if (!token || req.url.includes('/api/auth/')) {
    return next(req);
  }

  // Clonar el request con el header Authorization
  const authReq = req.clone({
    setHeaders: { Authorization: `Bearer ${token}` }
  });

  return next(authReq);
};
