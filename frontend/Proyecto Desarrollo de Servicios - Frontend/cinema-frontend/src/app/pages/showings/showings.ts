import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SidebarComponent } from '../../shared/sidebar/sidebar';
import { ShowingService } from '../../core/services/showing.service';
import { MovieService } from '../../core/services/movie.service';
import { Showing } from '../../models/showing.model';
import { Movie } from '../../models/movie.model';

@Component({
  selector: 'app-showings',
  standalone: true,
  imports: [CommonModule, FormsModule, SidebarComponent],
  templateUrl: './showings.html',
  styleUrl: './showings.css'
})
export class ShowingsComponent implements OnInit {

  showings: Showing[] = [];
  movies: Movie[] = [];
  showModal: boolean = false;
  isEditing: boolean = false;
  alertMessage: string = '';
  alertType: string = '';
  selectedMovieId: number = 0;
  currentShowing: Showing = this.emptyShowing();

  constructor(
    private showingService: ShowingService,
    private movieService: MovieService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadShowings();
    this.loadMovies();
  }

  loadShowings(): void {
    this.showingService.getAll().subscribe({
      next: (data) => {
        this.showings = data;
        this.cdr.detectChanges();
      },
      error: () => this.showAlert('Error al cargar funciones', 'danger')
    });
  }

  loadMovies(): void {
    this.movieService.getAll().subscribe({
      next: (data) => {
        this.movies = data;
        if (data.length > 0) this.selectedMovieId = data[0].id;
        this.cdr.detectChanges();
      },
      error: () => this.showAlert('Error al cargar películas', 'danger')
    });
  }

  emptyShowing(): Showing {
    return {
      id: 0, movieTitle: '', room: 'Sala 1',
      showDate: '', showTime: '', capacity: 0,
      availableSeats: 0, price: 0, status: 'SCHEDULED'
    };
  }

  openModal(): void {
    this.isEditing = false;
    this.currentShowing = this.emptyShowing();
    if (this.movies.length > 0)
      this.selectedMovieId = this.movies[0].id;
    this.showModal = true;
  }

  editShowing(showing: Showing): void {
    this.isEditing = true;
    this.currentShowing = { ...showing };
    const movie = this.movies.find(m => m.title === showing.movieTitle);
    if (movie) this.selectedMovieId = movie.id;
    this.showModal = true;
  }

  closeModal(): void {
    this.showModal = false;
  }

  saveShowing(): void {
    if (!this.currentShowing.showDate || !this.currentShowing.showTime ||
        !this.currentShowing.capacity || !this.currentShowing.price) {
      this.showAlert('Todos los campos son obligatorios', 'danger');
      return;
    }

    const data: any = {
      ...this.currentShowing,
      movieTitle: String(this.selectedMovieId)
    };

    if (this.isEditing) {
      this.showingService.update(this.currentShowing.id, data).subscribe({
        next: () => {
          this.showAlert('Función actualizada correctamente', 'success');
          this.closeModal();
          this.loadShowings();
        },
        error: () => this.showAlert('Error al actualizar función', 'danger')
      });
    } else {
      this.showingService.create(data).subscribe({
        next: () => {
          this.showAlert('Función creada correctamente', 'success');
          this.closeModal();
          this.loadShowings();
        },
        error: () => this.showAlert('Error al crear función', 'danger')
      });
    }
  }

  deleteShowing(id: number): void {
    if (!confirm('¿Eliminar esta función?')) return;
    this.showingService.delete(id).subscribe({
      next: () => {
        this.showAlert('Función eliminada correctamente', 'success');
        this.loadShowings();
      },
      error: () => this.showAlert('Error al eliminar función', 'danger')
    });
  }

  getBadgeClass(status: string): string {
    const badges: { [key: string]: string } = {
      'SCHEDULED': 'badge-info',
      'CANCELLED': 'badge-danger',
      'FINISHED':  'badge-primary'
    };
    return badges[status] || 'badge-info';
  }

  showAlert(message: string, type: string): void {
    this.alertMessage = message;
    this.alertType = type;
    setTimeout(() => {
      this.alertMessage = '';
      this.cdr.detectChanges();
    }, 4000);
  }
}