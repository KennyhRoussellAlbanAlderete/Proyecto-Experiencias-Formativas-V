import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SidebarComponent } from '../../shared/sidebar/sidebar';
import { MovieService } from '../../core/services/movie.service';
import { Movie } from '../../models/movie.model';

@Component({
  selector: 'app-movies',
  standalone: true,
  imports: [CommonModule, FormsModule, SidebarComponent],
  templateUrl: './movies.html',
  styleUrl: './movies.css'
})
export class MoviesComponent implements OnInit {

  movies: Movie[] = [];
  showModal: boolean = false;
  isEditing: boolean = false;
  alertMessage: string = '';
  alertType: string = '';
  currentMovie: Movie = this.emptyMovie();

  constructor(
    private movieService: MovieService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadMovies();
  }

  loadMovies(): void {
    this.movieService.getAll().subscribe({
      next: (data) => {
        this.movies = data;
        this.cdr.detectChanges();
      },
      error: () => this.showAlert('Error al cargar películas', 'danger')
    });
  }

  emptyMovie(): Movie {
    return {
      id: 0, title: '', genre: 'Accion',
      duration: 0, description: '', status: 'ACTIVE',imageUrl: ''
    };
  }

  openModal(): void {
    this.isEditing = false;
    this.currentMovie = this.emptyMovie();
    this.showModal = true;
  }

  editMovie(movie: Movie): void {
    this.isEditing = true;
    this.currentMovie = { ...movie };
    this.showModal = true;
  }

  closeModal(): void {
    this.showModal = false;
  }

  saveMovie(): void {
    if (!this.currentMovie.title || !this.currentMovie.duration) {
      this.showAlert('Título y duración son obligatorios', 'danger');
      return;
    }

    if (this.isEditing) {
      this.movieService.update(
          this.currentMovie.id, this.currentMovie).subscribe({
        next: () => {
          this.showAlert('Película actualizada correctamente', 'success');
          this.closeModal();
          this.loadMovies();
        },
        error: () => this.showAlert('Error al actualizar', 'danger')
      });
    } else {
      this.movieService.create(this.currentMovie).subscribe({
        next: () => {
          this.showAlert('Película creada correctamente', 'success');
          this.closeModal();
          this.loadMovies();
        },
        error: () => this.showAlert('Error al crear película', 'danger')
      });
    }
  }

  deleteMovie(id: number): void {
    if (!confirm('¿Estás seguro de eliminar esta película?')) return;
    this.movieService.delete(id).subscribe({
      next: () => {
        this.showAlert('Película eliminada correctamente', 'success');
        this.loadMovies();
      },
      error: () => this.showAlert('Error al eliminar película', 'danger')
    });
  }

  getBadgeClass(status: string): string {
    return status === 'ACTIVE' ? 'badge-success' : 'badge-danger';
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