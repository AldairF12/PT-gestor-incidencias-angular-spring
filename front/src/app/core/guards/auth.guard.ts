import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthStateService } from '../services/auth-state.service';

/**
 * Guard de autenticación (funcional, Angular 17+).
 * Redirige al login si el usuario no tiene sesión activa.
 */
export const authGuard: CanActivateFn = () => {
  const authState = inject(AuthStateService);
  const router = inject(Router);

  if (authState.sesion() !== null) {
    return true;
  }

  return router.createUrlTree(['/login']);
};
