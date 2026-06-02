import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { NavbarComponent } from '../../shared/navbar/navbar';
import { SnackService } from '../../core/services/snack.service';
import { AuthService } from '../../core/services/auth.service';
import { SnackProduct, SnackOrderItemRequest } from '../../models/snack.model';

@Component({
  selector: 'app-snacks',
  standalone: true,
  imports: [CommonModule, RouterModule, NavbarComponent],
  templateUrl: './snacks.html',
  styleUrl: './snacks.css'
})
export class SnacksComponent implements OnInit {

  products: SnackProduct[] = [];
  cart: { product: SnackProduct; quantity: number }[] = [];
  selectedCategory: string = 'TODOS';
  categories: string[] = ['TODOS', 'BEBIDA', 'COMIDA', 'DULCE', 'COMBO'];
  loading: boolean = true;
  ordering: boolean = false;
  alertMessage: string = '';
  alertType: string = '';

  constructor(
    private snackService: SnackService,
    private authService: AuthService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadProducts();
  }

  loadProducts(): void {
    this.snackService.getActiveProducts().subscribe({
      next: (data) => {
        this.products = data;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  get filteredProducts(): SnackProduct[] {
    if (this.selectedCategory === 'TODOS') return this.products;
    return this.products.filter(
      p => p.category === this.selectedCategory);
  }

  setCategory(category: string): void {
    this.selectedCategory = category;
  }

  getQuantityInCart(productId: number): number {
    const item = this.cart.find(c => c.product.id === productId);
    return item ? item.quantity : 0;
  }

  addToCart(product: SnackProduct): void {
    const item = this.cart.find(c => c.product.id === product.id);
    if (item) {
      item.quantity++;
    } else {
      this.cart.push({ product, quantity: 1 });
    }
    this.cdr.detectChanges();
  }

  removeFromCart(product: SnackProduct): void {
    const item = this.cart.find(c => c.product.id === product.id);
    if (item) {
      item.quantity--;
      if (item.quantity === 0) {
        this.cart = this.cart.filter(
          c => c.product.id !== product.id);
      }
    }
    this.cdr.detectChanges();
  }

  get cartTotal(): number {
    return this.cart.reduce(
      (total, item) => total + item.product.price * item.quantity, 0);
  }

  get cartCount(): number {
    return this.cart.reduce((total, item) => total + item.quantity, 0);
  }

  getSnackIcon(category: string): string {
    const icons: { [key: string]: string } = {
      'BEBIDA': '🥤',
      'COMIDA': '🍿',
      'DULCE':  '🍫',
      'COMBO':  '🎁'
    };
    return icons[category] || '🍽️';
  }

  placeOrder(): void {
    if (!this.authService.isLoggedIn()) {
      this.showAlert(
        'Debes iniciar sesión para hacer un pedido', 'danger');
      return;
    }

    if (this.cart.length === 0) {
      this.showAlert('Agrega productos al carrito', 'danger');
      return;
    }

    this.ordering = true;

    const username = this.authService.getUsername();

    this.snackService.getMyOrders(0).subscribe({
      next: () => {},
      error: () => {}
    });

    const items: SnackOrderItemRequest[] = this.cart.map(c => ({
      productId: c.product.id,
      quantity: c.quantity
    }));

    // Obtener userId desde tickets
    import('../../core/services/ticket.service').then(m => {
      const ticketService = new m.TicketService(
        (this as any).snackService['http']);
      ticketService.getAll().subscribe({
        next: (tickets) => {
          const myTicket = tickets.find(t => t.username === username);
          const userId = myTicket ? myTicket.id : 1;

          this.snackService.createOrder({ userId, items }).subscribe({
            next: () => {
              this.ordering = false;
              this.cart = [];
              this.showAlert(
                '¡Pedido realizado exitosamente!', 'success');
              this.loadProducts();
            },
            error: () => {
              this.ordering = false;
              this.showAlert('Error al realizar pedido', 'danger');
            }
          });
        }
      });
    });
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