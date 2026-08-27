import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, FormsModule, Validators } from '@angular/forms';
import { IncidenciaService, IncidenciaResponse } from '../../core/services/incidencia.service';
import { ToastService } from '../../core/services/toast.service';
import { AuthStateService } from '../../core/services/auth-state.service';

@Component({
  selector: 'app-incidencias',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './incidencias.component.html',
  styleUrl: './incidencias.component.css'
})
export class IncidenciasComponent implements OnInit {
  private readonly incidenciaService = inject(IncidenciaService);
  private readonly toastService = inject(ToastService);
  readonly authState = inject(AuthStateService);
  private readonly fb = inject(FormBuilder);

  incidencias = signal<IncidenciaResponse[]>([]);
  loading = signal<boolean>(true);

  // Modals state
  showCreateModal = signal<boolean>(false);
  showDetailModal = signal<boolean>(false);
  selectedIncidencia = signal<IncidenciaResponse | null>(null);
  
  // Edit mode state
  isEditing = signal<boolean>(false);

  // Filters state
  estadoFilter = signal<string>('');
  prioridadFilter = signal<string>('');

  // Forms
  incidenciaForm: FormGroup = this.fb.group({
    titulo: ['', [Validators.required, Validators.maxLength(100)]],
    descripcion: ['', [Validators.required]],
    prioridad: ['MEDIA', Validators.required]
  });

  comentarioForm: FormGroup = this.fb.group({
    comentario: ['', Validators.required]
  });

  ngOnInit() {
    this.loadIncidencias();
  }

  loadIncidencias() {
    this.loading.set(true);
    
    // Preparar parámetros de filtro si existen
    const estado = this.estadoFilter() || undefined;
    const prioridad = this.prioridadFilter() || undefined;

    this.incidenciaService.getIncidencias(estado, prioridad).subscribe({
      next: (data) => {
        // Ordenar por fecha (más recientes primero)
        this.incidencias.set(data.sort((a, b) => new Date(b.fechaRegistro).getTime() - new Date(a.fechaRegistro).getTime()));
        this.loading.set(false);
      },
      error: (err) => {
        this.toastService.error('Error al cargar incidencias');
        this.loading.set(false);
      }
    });
  }

  // --- Filtros ---
  onFilterChange() {
    this.loadIncidencias();
  }

  // --- Modal Backdrop ---
  closeOnBackdrop(event: MouseEvent, modalType: 'create' | 'detail') {
    // Si el clic fue exactamente en el overlay (fondo oscuro) y no en el contenido
    if ((event.target as HTMLElement).classList.contains('modal-overlay')) {
      if (modalType === 'create') this.closeCreateModal();
      if (modalType === 'detail') this.closeDetailModal();
    }
  }

  // --- Crear Incidencia ---
  openCreateModal() {
    this.incidenciaForm.reset({ prioridad: 'MEDIA' });
    this.showCreateModal.set(true);
  }

  closeCreateModal() {
    this.showCreateModal.set(false);
  }

  onSubmitIncidencia() {
    if (this.incidenciaForm.invalid) {
      this.incidenciaForm.markAllAsTouched();
      return;
    }
    
    this.incidenciaService.createIncidencia(this.incidenciaForm.value).subscribe({
      next: () => {
        this.toastService.success('Incidencia creada correctamente');
        this.closeCreateModal();
        this.loadIncidencias();
      },
      error: () => this.toastService.error('Error al crear la incidencia')
    });
  }

  // --- Ver / Actualizar Detalles ---
  openDetail(incidencia: IncidenciaResponse) {
    this.selectedIncidencia.set(incidencia);
    this.showDetailModal.set(true);
    this.isEditing.set(false);
    this.comentarioForm.reset();
  }

  closeDetailModal() {
    this.showDetailModal.set(false);
    this.selectedIncidencia.set(null);
    this.isEditing.set(false);
  }

  // --- Editar ---
  enableEditMode() {
    const inc = this.selectedIncidencia();
    if (!inc) return;
    
    // Llenar el formulario con los datos actuales
    this.incidenciaForm.patchValue({
      titulo: inc.titulo,
      descripcion: inc.descripcion,
      prioridad: inc.prioridad
    });
    this.isEditing.set(true);
  }

  cancelEditMode() {
    this.isEditing.set(false);
  }

  onSubmitEdit() {
    const inc = this.selectedIncidencia();
    if (!inc || this.incidenciaForm.invalid) return;

    this.incidenciaService.updateIncidencia(inc.id, this.incidenciaForm.value).subscribe({
      next: (updated) => {
        this.toastService.success('Incidencia actualizada correctamente');
        this.selectedIncidencia.set(updated);
        this.isEditing.set(false);
        this.loadIncidencias();
      },
      error: () => this.toastService.error('Error al actualizar la incidencia')
    });
  }

  updateEstado(event: Event) {
    const selectElement = event.target as HTMLSelectElement;
    const nuevoEstado = selectElement.value as 'ABIERTO' | 'EN_PROCESO' | 'CERRADO';
    
    const inc = this.selectedIncidencia();
    if (!inc) return;

    this.incidenciaService.updateEstado(inc.id, nuevoEstado).subscribe({
      next: (updated) => {
        this.toastService.success('Estado actualizado a ' + nuevoEstado);
        this.selectedIncidencia.set(updated);
        this.loadIncidencias();
      },
      error: () => {
        this.toastService.error('Error al actualizar estado');
        // Revertir el select visualmente en caso de error
        selectElement.value = inc.estado;
      }
    });
  }

  onSubmitComentario() {
    const inc = this.selectedIncidencia();
    if (!inc || this.comentarioForm.invalid) return;

    this.incidenciaService.addComentario(inc.id, this.comentarioForm.value).subscribe({
      next: (comentario) => {
        this.toastService.success('Comentario agregado');
        this.comentarioForm.reset();
        
        // Refrescar incidencia actual
        this.incidenciaService.getIncidencia(inc.id).subscribe(res => {
          this.selectedIncidencia.set(res);
        });
      },
      error: () => this.toastService.error('Error al agregar comentario')
    });
  }

  // --- Eliminar ---
  deleteIncidencia(id: number) {
    if (!confirm('¿Estás seguro de que deseas eliminar esta incidencia? Esta acción no se puede deshacer.')) return;

    this.incidenciaService.deleteIncidencia(id).subscribe({
      next: () => {
        this.toastService.success('Incidencia eliminada');
        this.loadIncidencias();
      },
      error: () => this.toastService.error('No tienes permisos para eliminar')
    });
  }
}