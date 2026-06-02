import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SidebarComponent } from '../../shared/sidebar/sidebar';
import { AccessService } from '../../core/services/access.service';
import { TicketService } from '../../core/services/ticket.service';
import { UserService } from '../../core/services/user.service';
import { AccessLog, AccessRequest } from '../../models/access.model';
import { Ticket } from '../../models/ticket.model';
import { User } from '../../models/user.model';

@Component({
  selector: 'app-access',
  standalone: true,
  imports: [CommonModule, FormsModule, SidebarComponent],
  templateUrl: './access.html',
  styleUrl: './access.css'
})
export class AccessComponent implements OnInit {

  logs: AccessLog[] = [];
  tickets: Ticket[] = [];
  users: User[] = [];
  showModal: boolean = false;
  alertMessage: string = '';
  alertType: string = '';
  totalGranted: number = 0;
  totalDenied: number = 0;

  accessRequest: AccessRequest = {
    ticketId: 0, validatedBy: 0
  };

  constructor(
    private accessService: AccessService,
    private ticketService: TicketService,
    private userService: UserService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadLogs();
  }

  loadLogs(): void {
    this.accessService.getAll().subscribe({
      next: (data) => {
        this.logs = data.reverse();
        this.totalGranted = data.filter(l => l.status === 'GRANTED').length;
        this.totalDenied = data.filter(l => l.status === 'DENIED').length;
        this.cdr.detectChanges();
      },
      error: () => this.showAlert('Error al cargar accesos', 'danger')
    });
  }

  openModal(): void {
    this.ticketService.getAll().subscribe({
      next: (data) => {
        this.tickets = data.filter(t => t.status === 'ACTIVE');
        if (this.tickets.length > 0)
          this.accessRequest.ticketId = this.tickets[0].id;
        this.cdr.detectChanges();
      }
    });

    this.userService.getAll().subscribe({
      next: (data) => {
        this.users = data;
        if (data.length > 0)
          this.accessRequest.validatedBy = data[0].id;
        this.cdr.detectChanges();
      }
    });

    this.showModal = true;
  }

  closeModal(): void {
    this.showModal = false;
  }

  validateAccess(): void {
    this.accessService.validate(this.accessRequest).subscribe({
      next: (result) => {
        const msg = result.status === 'GRANTED'
          ? '✅ Acceso PERMITIDO correctamente'
          : '❌ Acceso DENEGADO: ' + result.denialReason;
        const type = result.status === 'GRANTED' ? 'success' : 'danger';
        this.showAlert(msg, type);
        this.closeModal();
        this.loadLogs();
      },
      error: () => this.showAlert('Error al validar acceso', 'danger')
    });
  }

  deleteLog(id: number): void {
    if (!confirm('¿Eliminar este registro?')) return;
    this.accessService.delete(id).subscribe({
      next: () => {
        this.showAlert('Registro eliminado correctamente', 'success');
        this.loadLogs();
      },
      error: () => this.showAlert('Error al eliminar', 'danger')
    });
  }

  getBadgeClass(status: string): string {
    return status === 'GRANTED' ? 'badge-success' : 'badge-danger';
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