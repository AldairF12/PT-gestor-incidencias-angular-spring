import { Component, inject } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { ToastContainerComponent } from './shared/toast-container/toast-container.component';
import { ThemeService } from './core/services/theme.service';

/**
 * Componente raíz de la aplicación.
 * Solo provee el router-outlet; el layout y toasts se manejan por rutas.
 */
@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, ToastContainerComponent],
  template: `
    <router-outlet></router-outlet>
    <app-toast-container></app-toast-container>
  `
})
export class App {
  // Inyectar el ThemeService aquí asegura que se inicialice y aplique el tema globalmente
  // tan pronto como la aplicación arranca (incluso en la página de login).
  private readonly themeService = inject(ThemeService);
}
