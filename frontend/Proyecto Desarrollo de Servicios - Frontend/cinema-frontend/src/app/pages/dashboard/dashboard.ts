import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { SidebarComponent } from '../../shared/sidebar/sidebar';
import { MovieService } from '../../core/services/movie.service';
import { ShowingService } from '../../core/services/showing.service';
import { TicketService } from '../../core/services/ticket.service';
import { SnackService } from '../../core/services/snack.service';
import { AccessService } from '../../core/services/access.service';
import { UserService } from '../../core/services/user.service';
import { Ticket } from '../../models/ticket.model';
import { AccessLog } from '../../models/access.model';
import { forkJoin } from 'rxjs';


@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule, SidebarComponent],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class DashboardComponent implements OnInit {

  totalMovies: number = 0;
  totalShowings: number = 0;
  totalTickets: number = 0;
  totalSnacks: number = 0;
  totalAccess: number = 0;
  totalUsers: number = 0;

  lastTickets: Ticket[] = [];
  lastAccess: AccessLog[] = [];

  constructor(
    private movieService: MovieService,
    private showingService: ShowingService,
    private ticketService: TicketService,
    private snackService: SnackService,
    private accessService: AccessService,
    private userService: UserService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadStats();
  }

  loadStats(): void {
  this.movieService.getAll().subscribe({
    next: (data) => {
      this.totalMovies = data.length;
      this.cdr.detectChanges();  // ← agrega esto
    },
    error: () => {}
  });

  this.showingService.getAll().subscribe({
    next: (data) => {
      this.totalShowings = data.length;
      this.cdr.detectChanges();
    },
    error: () => {}
  });

  this.ticketService.getAll().subscribe({
    next: (data) => {
      this.totalTickets = data.length;
      this.lastTickets = data.slice(-5).reverse();
      this.cdr.detectChanges();
    },
    error: () => {}
  });

  this.snackService.getAllProducts().subscribe({
    next: (data) => {
      this.totalSnacks = data.length;
      this.cdr.detectChanges();
    },
    error: () => {}
  });

  this.accessService.getAll().subscribe({
    next: (data) => {
      this.totalAccess = data.length;
      this.lastAccess = data.slice(-5).reverse();
      this.cdr.detectChanges();
    },
    error: () => {}
  });

  this.userService.getAll().subscribe({
    next: (data) => {
      this.totalUsers = data.length;
      this.cdr.detectChanges();
    },
    error: () => {}
  });
}

  getBadgeClass(status: string): string {
    const badges: { [key: string]: string } = {
      'ACTIVE':     'badge-success',
      'CANCELLED':  'badge-danger',
      'GRANTED':    'badge-success',
      'DENIED':     'badge-danger',
      'COMPLETED':  'badge-success',
      'PENDING':    'badge-warning',
      'SCHEDULED':  'badge-info',
      'FINISHED':   'badge-primary'
    };
    return badges[status] || 'badge-info';
  }
}