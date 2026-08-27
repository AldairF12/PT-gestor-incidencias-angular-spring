import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterOutlet, RouterLink, RouterLinkActive, Router } from '@angular/router';
import { AuthStateService } from '../../core/services/auth-state.service';
import { ThemeService, Theme } from '../../core/services/theme.service';
import { ToastContainerComponent } from '../toast-container/toast-container.component';

@Component({
  selector: 'app-layout',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink, RouterLinkActive, ToastContainerComponent],
  templateUrl: './layout.component.html',
  styleUrl: './layout.component.css'
})
export class LayoutComponent {
  readonly authState = inject(AuthStateService);
  readonly themeService = inject(ThemeService);
  private router = inject(Router);

  logout() {
    this.authState.cerrarSesion();
    this.router.navigate(['/login']);
  }

  setTheme(theme: Theme) {
    this.themeService.setTheme(theme);
  }
}
