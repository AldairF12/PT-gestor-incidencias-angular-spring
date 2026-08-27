import { Component, inject, signal, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { IncidenciaService, DashboardResponse, IncidenciaResponse } from '../../core/services/incidencia.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.css'
})
export class DashboardComponent implements OnInit {
  private readonly incidenciaService = inject(IncidenciaService);

  dashboardData = signal<DashboardResponse | null>(null);
  recentIncidencias = signal<IncidenciaResponse[]>([]);
  loading = signal<boolean>(true);

  ngOnInit() {
    this.loadData();
  }

  private loadData() {
    this.incidenciaService.getDashboardMetrics().subscribe({
      next: (res) => {
        this.dashboardData.set(res);
      },
      error: (err) => console.error('Error fetching dashboard', err)
    });

    this.incidenciaService.getIncidencias().subscribe({
      next: (res) => {
        // Obtener las 5 incidencias más recientes
        const recent = res
          .sort((a, b) => new Date(b.fechaRegistro).getTime() - new Date(a.fechaRegistro).getTime())
          .slice(0, 5);
        this.recentIncidencias.set(recent);
        this.loading.set(false);
      },
      error: (err) => {
        console.error('Error fetching incidencias', err);
        this.loading.set(false);
      }
    });
  }

  get resolutionPercentage(): number {
    const data = this.dashboardData();
    if (!data || data.total === 0) return 0;
    return Math.round((data.cerradas / data.total) * 100);
  }
}