import { Injectable, signal } from '@angular/core';

export interface Toast {
  id: number;
  message: string;
  type: 'success' | 'error' | 'info';
}

/**
 * Servicio para mostrar notificaciones toast (éxito, error, info).
 * Usa Signals para actualización reactiva del componente de toasts.
 */
@Injectable({ providedIn: 'root' })
export class ToastService {

  readonly toasts = signal<Toast[]>([]);
  private counter = 0;

  success(message: string): void { this.add(message, 'success'); }
  error(message: string): void   { this.add(message, 'error');   }
  info(message: string): void    { this.add(message, 'info');    }

  private add(message: string, type: Toast['type']): void {
    const id = ++this.counter;
    this.toasts.update(list => [...list, { id, message, type }]);
    // Auto-remover tras 3.5 segundos
    setTimeout(() => this.remove(id), 3500);
  }

  remove(id: number): void {
    this.toasts.update(list => list.filter(t => t.id !== id));
  }
}
