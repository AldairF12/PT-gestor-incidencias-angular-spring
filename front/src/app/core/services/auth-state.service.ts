import { Injectable, signal } from '@angular/core';
import { UsuarioSesion, LoginResponse } from '../models/models';

/**
 * Servicio de autenticación local.
 * Gestiona el token JWT y la sesión del usuario en localStorage.
 * Usa Signals (Angular 17+) para reactividad sin subscripciones.
 */
@Injectable({ providedIn: 'root' })
export class AuthStateService {

  private readonly STORAGE_KEY = 'incidencias_session';

  /** Signal reactivo con la sesión actual del usuario (null = no autenticado) */
  readonly sesion = signal<UsuarioSesion | null>(this.cargarSesion());

  /** Guarda la sesión tras un login exitoso */
  guardarSesion(loginResponse: LoginResponse): void {
    const sesion: UsuarioSesion = {
      username: loginResponse.username,
      rol: loginResponse.rol,
      token: loginResponse.token
    };
    localStorage.setItem(this.STORAGE_KEY, JSON.stringify(sesion));
    this.sesion.set(sesion);
  }

  /** Elimina la sesión (logout) */
  cerrarSesion(): void {
    localStorage.removeItem(this.STORAGE_KEY);
    this.sesion.set(null);
  }

  /** Obtiene el token JWT actual para el interceptor HTTP */
  getToken(): string | null {
    return this.sesion()?.token ?? null;
  }

  /** Comprueba si el usuario tiene rol ADMIN */
  esAdmin(): boolean {
    return this.sesion()?.rol === 'ADMIN';
  }

  /** Carga la sesión desde localStorage al iniciar la app */
  private cargarSesion(): UsuarioSesion | null {
    try {
      const raw = localStorage.getItem(this.STORAGE_KEY);
      return raw ? JSON.parse(raw) : null;
    } catch {
      return null;
    }
  }
}
