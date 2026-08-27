import { Injectable, effect, signal } from '@angular/core';

export type Theme = 'light' | 'dark' | 'system';

@Injectable({
  providedIn: 'root'
})
export class ThemeService {
  
  // Guardamos la preferencia elegida (light, dark o system)
  themePreference = signal<Theme>('system');
  
  // Guardamos el tema actual real que se está aplicando (light o dark)
  activeTheme = signal<'light' | 'dark'>('light');

  constructor() {
    this.initTheme();

    // Efecto para aplicar la clase en el HTML cuando cambia el tema activo
    effect(() => {
      const theme = this.activeTheme();
      document.documentElement.setAttribute('data-theme', theme);
    });
  }

  private initTheme(): void {
    // 1. Intentar cargar de localStorage
    const stored = localStorage.getItem('app-theme') as Theme | null;
    if (stored) {
      this.themePreference.set(stored);
    }

    // 2. Escuchar cambios de preferencia del sistema
    const mediaQuery = window.matchMedia('(prefers-color-scheme: dark)');
    
    const updateActiveTheme = () => {
      const pref = this.themePreference();
      if (pref === 'system') {
        this.activeTheme.set(mediaQuery.matches ? 'dark' : 'light');
      } else {
        this.activeTheme.set(pref);
      }
    };

    // Actualizar inicial
    updateActiveTheme();

    // Listener para cuando el OS cambia de tema
    mediaQuery.addEventListener('change', () => {
      if (this.themePreference() === 'system') {
        updateActiveTheme();
      }
    });

    // Efecto para recalcular si el usuario cambia su preferencia
    effect(() => {
      const pref = this.themePreference();
      localStorage.setItem('app-theme', pref);
      
      if (pref === 'system') {
        this.activeTheme.set(mediaQuery.matches ? 'dark' : 'light');
      } else {
        this.activeTheme.set(pref);
      }
    });
  }

  setTheme(theme: Theme): void {
    this.themePreference.set(theme);
  }
}
