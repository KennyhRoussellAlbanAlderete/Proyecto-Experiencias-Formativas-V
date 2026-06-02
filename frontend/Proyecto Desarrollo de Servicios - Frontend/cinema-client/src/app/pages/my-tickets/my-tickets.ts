import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { NavbarComponent } from '../../shared/navbar/navbar';
import { TicketService } from '../../core/services/ticket.service';
import { AuthService } from '../../core/services/auth.service';
import { Ticket } from '../../models/ticket.model';

@Component({
  selector: 'app-my-tickets',
  standalone: true,
  imports: [CommonModule, RouterModule, NavbarComponent],
  templateUrl: './my-tickets.html',
  styleUrl: './my-tickets.css'
})
export class MyTicketsComponent implements OnInit {

  tickets: Ticket[] = [];
  loading: boolean = true;
  alertMessage: string = '';
  alertType: string = '';

  constructor(
    private ticketService: TicketService,
    private authService: AuthService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadTickets();
  }

  loadTickets(): void {
    const username = this.authService.getUsername();
    this.ticketService.getAll().subscribe({
      next: (data) => {
        this.tickets = data
          .filter(t => t.username === username)
          .reverse();
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  cancelTicket(id: number): void {
    if (!confirm('¿Cancelar este boleto?')) return;
    this.ticketService.cancel(id).subscribe({
      next: () => {
        this.showAlert('Boleto cancelado correctamente', 'success');
        this.loadTickets();
      },
      error: () => {
        this.showAlert('Error al cancelar boleto', 'danger');
      }
    });
  }

  get activeTickets(): Ticket[] {
    return this.tickets.filter(t => t.status === 'ACTIVE');
  }

  get cancelledTickets(): Ticket[] {
    return this.tickets.filter(t => t.status === 'CANCELLED');
  }

  showAlert(message: string, type: string): void {
    this.alertMessage = message;
    this.alertType = type;
    this.cdr.detectChanges();
    setTimeout(() => {
      this.alertMessage = '';
      this.cdr.detectChanges();
    }, 4000);
  }
}