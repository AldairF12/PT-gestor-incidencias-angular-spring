// ============================================
// Modelos de dominio del sistema de incidencias
// ============================================

export type Rol = 'ADMIN' | 'SOPORTE';
export type EstadoIncidencia = 'ABIERTO' | 'EN_PROCESO' | 'CERRADO';
export type Prioridad = 'ALTA' | 'MEDIA' | 'BAJA';

export interface LoginRequest {
  username: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  username: string;
  rol: Rol;
}

export interface IncidenciaRequest {
  titulo: string;
  descripcion: string;
  prioridad: Prioridad;
  estado: EstadoIncidencia;
}

export interface ComentarioResponse {
  id: number;
  comentario: string;
  fecha: string;
  usuarioUsername: string;
}

export interface IncidenciaResponse {
  id: number;
  titulo: string;
  descripcion: string;
  prioridad: Prioridad;
  estado: EstadoIncidencia;
  fechaRegistro: string;
  fechaCierre: string | null;
  fechaActualizacion: string;
  usuarioUsername: string;
  usuarioId: number;
  comentarios: ComentarioResponse[];
}

export interface DashboardResponse {
  total: number;
  abiertas: number;
  enProceso: number;
  cerradas: number;
  prioridadAlta: number;
  prioridadMedia: number;
  prioridadBaja: number;
}

export interface ComentarioRequest {
  comentario: string;
}

/** Usuario en sesión, guardado en localStorage */
export interface UsuarioSesion {
  username: string;
  rol: Rol;
  token: string;
}
