import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface IncidenciaResponse {
  id: number;
  titulo: string;
  descripcion: string;
  prioridad: 'ALTA' | 'MEDIA' | 'BAJA';
  estado: 'ABIERTO' | 'EN_PROCESO' | 'CERRADO';
  fechaRegistro: string;
  fechaCierre: string | null;
  fechaActualizacion: string;
  usuarioUsername: string;
  usuarioId: number;
  comentarios: ComentarioResponse[];
}

export interface ComentarioResponse {
  id: number;
  comentario: string;
  fecha: string;
  usuarioUsername: string;
}

export interface IncidenciaRequest {
  titulo: string;
  descripcion: string;
  prioridad: 'ALTA' | 'MEDIA' | 'BAJA';
}

export interface ComentarioRequest {
  comentario: string;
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

@Injectable({
  providedIn: 'root'
})
export class IncidenciaService {
  private readonly http = inject(HttpClient);
  private readonly BASE_URL = 'http://localhost:8080/api/incidencias';

  getIncidencias(estado?: string, prioridad?: string): Observable<IncidenciaResponse[]> {
    let params = new HttpParams();
    if (estado) {
      params = params.set('estado', estado);
    }
    if (prioridad) {
      params = params.set('prioridad', prioridad);
    }
    return this.http.get<IncidenciaResponse[]>(this.BASE_URL, { params });
  }

  getIncidencia(id: number): Observable<IncidenciaResponse> {
    return this.http.get<IncidenciaResponse>(`${this.BASE_URL}/${id}`);
  }

  createIncidencia(req: IncidenciaRequest): Observable<IncidenciaResponse> {
    return this.http.post<IncidenciaResponse>(this.BASE_URL, req);
  }

  updateIncidencia(id: number, req: IncidenciaRequest): Observable<IncidenciaResponse> {
    return this.http.put<IncidenciaResponse>(`${this.BASE_URL}/${id}`, req);
  }

  updateEstado(id: number, estado: 'ABIERTO' | 'EN_PROCESO' | 'CERRADO'): Observable<IncidenciaResponse> {
    return this.http.put<IncidenciaResponse>(`${this.BASE_URL}/${id}/estado?estado=${estado}`, {});
  }

  deleteIncidencia(id: number): Observable<void> {
    return this.http.delete<void>(`${this.BASE_URL}/${id}`);
  }

  addComentario(id: number, req: ComentarioRequest): Observable<ComentarioResponse> {
    return this.http.post<ComentarioResponse>(`${this.BASE_URL}/${id}/comentarios`, req);
  }

  getDashboardMetrics(): Observable<DashboardResponse> {
    return this.http.get<DashboardResponse>(`${this.BASE_URL}/dashboard`);
  }
}