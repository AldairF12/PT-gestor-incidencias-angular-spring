import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { tap } from 'rxjs/operators';
import { LoginRequest, LoginResponse } from '../models/models';
import { AuthStateService } from './auth-state.service';

/**
 * Servicio HTTP para autenticación.
 * Se comunica con el endpoint /api/auth/login del backend Spring Boot.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {

  private readonly http = inject(HttpClient);
  private readonly authState = inject(AuthStateService);
  private readonly BASE_URL = 'http://localhost:8080/api/auth';

  /**
   * Envía credenciales al backend y, si es exitoso,
   * guarda el token en la sesión local.
   */
  login(request: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.BASE_URL}/login`, request).pipe(
      tap(response => this.authState.guardarSesion(response))
    );
  }

  logout(): void {
    this.authState.cerrarSesion();
  }
}
