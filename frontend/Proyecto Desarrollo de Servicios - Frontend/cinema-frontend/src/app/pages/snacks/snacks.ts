import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SidebarComponent } from '../../shared/sidebar/sidebar';
import { SnackService } from '../../core/services/snack.service';
import { UserService } from '../../core/services/user.service';
import { SnackProduct, SnackOrder,
         SnackOrderRequest,
         SnackOrderItemRequest } from '../../models/snack.model';
import { User } from '../../models/user.model';

@Component({
  selector: 'app-snacks',
  standalone: true,
  imports: [CommonModule, FormsModule, SidebarComponent],
  templateUrl: './snacks.html',
  styleUrl: './snacks.css'
})
export class SnacksComponent implements OnInit {

  products: SnackProduct[] = [];
  orders: SnackOrder[] = [];
  users: User[] = [];
  showProductModal: boolean = false;
  showOrderModal: boolean = false;
  isEditing: boolean = false;
  alertMessage: string = '';
  alertType: string = '';
  currentProduct: SnackProduct = this.emptyProduct();
  orderRequest: SnackOrderRequest = { userId: 0, items: [] };
  orderItems: SnackOrderItemRequest[] = [{ productId: 0, quantity: 1 }];

  constructor(
    private snackService: SnackService,
    private userService: UserService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadProducts();
    this.loadOrders();
  }

  loadProducts(): void {
    this.snackService.getAllProducts().subscribe({
      next: (data) => {
        this.products = data;
        this.cdr.detectChanges();
      },
      error: () => this.showAlert('Error al cargar productos', 'danger')
    });
  }

  loadOrders(): void {
    this.snackService.getAllOrders().subscribe({
      next: (data) => {
        this.orders = data;
        this.cdr.detectChanges();
      },
      error: () => this.showAlert('Error al cargar órdenes', 'danger')
    });
  }

  emptyProduct(): SnackProduct {
    return {
      id: 0, name: '', description: '',
      price: 0, stock: 0, category: 'BEBIDA', status: 'ACTIVE'
    };
  }

  openProductModal(): void {
    this.isEditing = false;
    this.currentProduct = this.emptyProduct();
    this.showProductModal = true;
  }

  editProduct(product: SnackProduct): void {
    this.isEditing = true;
    this.currentProduct = { ...product };
    this.showProductModal = true;
  }

  closeProductModal(): void {
    this.showProductModal = false;
  }

  saveProduct(): void {
    if (!this.currentProduct.name ||
        !this.currentProduct.price ||
        !this.currentProduct.stock) {
      this.showAlert('Nombre, precio y stock son obligatorios', 'danger');
      return;
    }

    if (this.isEditing) {
      this.snackService.updateProduct(
          this.currentProduct.id, this.currentProduct).subscribe({
        next: () => {
          this.showAlert('Producto actualizado correctamente', 'success');
          this.closeProductModal();
          this.loadProducts();
        },
        error: () => this.showAlert('Error al actualizar', 'danger')
      });
    } else {
      this.snackService.createProduct(this.currentProduct).subscribe({
        next: () => {
          this.showAlert('Producto creado correctamente', 'success');
          this.closeProductModal();
          this.loadProducts();
        },
        error: () => this.showAlert('Error al crear producto', 'danger')
      });
    }
  }

  deleteProduct(id: number): void {
    if (!confirm('¿Eliminar este producto?')) return;
    this.snackService.deleteProduct(id).subscribe({
      next: () => {
        this.showAlert('Producto eliminado correctamente', 'success');
        this.loadProducts();
      },
      error: () => this.showAlert('Error al eliminar', 'danger')
    });
  }

  openOrderModal(): void {
    this.userService.getAll().subscribe({
      next: (data) => {
        this.users = data;
        this.orderRequest.userId = data.length > 0 ? data[0].id : 0;
        this.cdr.detectChanges();
      }
    });
    this.orderItems = [{ productId: this.products[0]?.id || 0, quantity: 1 }];
    this.showOrderModal = true;
  }

  closeOrderModal(): void {
    this.showOrderModal = false;
  }

  addOrderItem(): void {
    this.orderItems.push({
      productId: this.products[0]?.id || 0, quantity: 1
    });
  }

  removeOrderItem(index: number): void {
    this.orderItems.splice(index, 1);
  }

  saveOrder(): void {
    if (!this.orderItems.length) {
      this.showAlert('Agrega al menos un producto', 'danger');
      return;
    }

    const request: SnackOrderRequest = {
      userId: this.orderRequest.userId,
      items: this.orderItems
    };

    this.snackService.createOrder(request).subscribe({
      next: () => {
        this.showAlert('Orden creada correctamente', 'success');
        this.closeOrderModal();
        this.loadOrders();
        this.loadProducts();
      },
      error: () => this.showAlert('Error al crear orden', 'danger')
    });
  }

  cancelOrder(id: number): void {
    if (!confirm('¿Cancelar esta orden?')) return;
    this.snackService.cancelOrder(id).subscribe({
      next: () => {
        this.showAlert('Orden cancelada correctamente', 'success');
        this.loadOrders();
        this.loadProducts();
      },
      error: () => this.showAlert('Error al cancelar orden', 'danger')
    });
  }

  deleteOrder(id: number): void {
    if (!confirm('¿Eliminar esta orden?')) return;
    this.snackService.deleteOrder(id).subscribe({
      next: () => {
        this.showAlert('Orden eliminada correctamente', 'success');
        this.loadOrders();
      },
      error: () => this.showAlert('Error al eliminar orden', 'danger')
    });
  }

  getStockBadge(stock: number): string {
    return stock > 10 ? 'badge-success' : 'badge-danger';
  }

  getBadgeClass(status: string): string {
    const badges: { [key: string]: string } = {
      'ACTIVE': 'badge-success', 'INACTIVE': 'badge-danger',
      'COMPLETED': 'badge-success', 'CANCELLED': 'badge-danger',
      'PENDING': 'badge-warning'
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