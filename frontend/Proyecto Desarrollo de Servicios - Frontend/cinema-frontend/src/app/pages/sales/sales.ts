import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SidebarComponent } from '../../shared/sidebar/sidebar';
import { SaleService } from '../../core/services/sale.service';
import { UserService } from '../../core/services/user.service';
import { TicketService } from '../../core/services/ticket.service';
import { SnackService } from '../../core/services/snack.service';
import { Sale, SaleRequest } from '../../models/sale.model';
import { User } from '../../models/user.model';
import { Ticket } from '../../models/ticket.model';
import { SnackOrder } from '../../models/snack.model';

@Component({
  selector: 'app-sales',
  standalone: true,
  imports: [CommonModule, FormsModule, SidebarComponent],
  templateUrl: './sales.html',
  styleUrl: './sales.css'
})
export class SalesComponent implements OnInit {

  sales: Sale[] = [];
  users: User[] = [];
  tickets: Ticket[] = [];
  snackOrders: SnackOrder[] = [];
  selectedSale: Sale | null = null;
  showModal: boolean = false;
  showDetailModal: boolean = false;
  showPrintModal: boolean = false;
  alertMessage: string = '';
  alertType: string = '';

  saleRequest: SaleRequest = {
    userId: 0,
    cashierId: 0,
    ticketIds: [],
    snackOrderId: null
  };

  selectedTicketIds: number[] = [];

  constructor(
    private saleService: SaleService,
    private userService: UserService,
    private ticketService: TicketService,
    private snackService: SnackService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadSales();
  }

  loadSales(): void {
    this.saleService.getAll().subscribe({
      next: (data) => {
        this.sales = data.reverse();
        this.cdr.detectChanges();
      },
      error: () => this.showAlert('Error al cargar ventas', 'danger')
    });
  }

  openModal(): void {
    this.saleRequest = {
      userId: 0,
      cashierId: 0,
      ticketIds: [],
      snackOrderId: null
    };
    this.selectedTicketIds = [];

    this.userService.getAll().subscribe({
      next: (data) => {
        this.users = data;
        if (data.length > 0) {
          this.saleRequest.userId = data[0].id;
          this.saleRequest.cashierId = data[0].id;
        }
        this.cdr.detectChanges();
      }
    });

    this.ticketService.getAll().subscribe({
      next: (data) => {
        this.tickets = data.filter(t => t.status === 'ACTIVE');
        this.cdr.detectChanges();
      }
    });

    this.snackService.getAllOrders().subscribe({
      next: (data) => {
        this.snackOrders = data.filter(
          o => o.status === 'COMPLETED');
        this.cdr.detectChanges();
      }
    });

    this.showModal = true;
  }

  closeModal(): void {
    this.showModal = false;
  }

  toggleTicket(ticketId: number): void {
    const index = this.selectedTicketIds.indexOf(ticketId);
    if (index === -1) {
      this.selectedTicketIds.push(ticketId);
    } else {
      this.selectedTicketIds.splice(index, 1);
    }
    this.cdr.detectChanges();
  }

  isTicketSelected(ticketId: number): boolean {
    return this.selectedTicketIds.includes(ticketId);
  }

  saveSale(): void {
    if (!this.saleRequest.userId || !this.saleRequest.cashierId) {
      this.showAlert('Selecciona usuario y cajero', 'danger');
      return;
    }

    if (this.selectedTicketIds.length === 0 &&
        !this.saleRequest.snackOrderId) {
      this.showAlert(
        'Selecciona al menos un boleto o una orden', 'danger');
      return;
    }

    this.saleRequest.ticketIds = this.selectedTicketIds;

    this.saleService.create(this.saleRequest).subscribe({
      next: () => {
        this.showAlert('Venta registrada correctamente', 'success');
        this.closeModal();
        this.loadSales();
      },
      error: () => this.showAlert('Error al registrar venta', 'danger')
    });
  }

  viewDetail(sale: Sale): void {
    this.selectedSale = sale;
    this.showDetailModal = true;
  }

  closeDetailModal(): void {
    this.showDetailModal = false;
    this.selectedSale = null;
  }

  printSale(sale: Sale): void {
    this.selectedSale = sale;
    this.showPrintModal = true;
    setTimeout(() => {
      window.print();
      this.showPrintModal = false;
    }, 500);
  }

  cancelSale(id: number): void {
    if (!confirm('¿Cancelar esta venta?')) return;
    this.saleService.cancel(id).subscribe({
      next: () => {
        this.showAlert('Venta cancelada correctamente', 'success');
        this.loadSales();
      },
      error: () => this.showAlert('Error al cancelar venta', 'danger')
    });
  }

  deleteSale(id: number): void {
    if (!confirm('¿Eliminar esta venta?')) return;
    this.saleService.delete(id).subscribe({
      next: () => {
        this.showAlert('Venta eliminada correctamente', 'success');
        this.loadSales();
      },
      error: () => this.showAlert('Error al eliminar venta', 'danger')
    });
  }

  getSaleTypeBadge(type: string): string {
    const badges: { [key: string]: string } = {
      'TICKET': 'badge-info',
      'SNACK':  'badge-warning',
      'MIXED':  'badge-primary'
    };
    return badges[type] || 'badge-info';
  }

  getBadgeClass(status: string): string {
    return status === 'COMPLETED' ? 'badge-success' : 'badge-danger';
  }

  get sale(): any {
    return this.selectedSale;
  }
  
  hasTickets(): boolean {
    return !!(this.selectedSale?.tickets?.length);
  }

  hasSnacks(): boolean {
    return !!(this.selectedSale?.snacks?.length);
  }

  /**
   * Calcula el subtotal acumulado de los boletos asociados a la venta actual
   * @param tickets Arreglo de boletos (Ticket)
   */
  getTicketsSubtotal(tickets: any[]): number {
    if (!tickets || tickets.length === 0) return 0;
    return tickets.reduce((sum, ticket) => sum + (ticket.price || 0), 0);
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