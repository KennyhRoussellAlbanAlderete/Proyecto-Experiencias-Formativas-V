import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SidebarComponent } from '../../shared/sidebar/sidebar';
import { UserService } from '../../core/services/user.service';
import { AuthService } from '../../core/services/auth.service';
import { User, RegisterRequest } from '../../models/user.model';

@Component({
  selector: 'app-users',
  standalone: true,
  imports: [CommonModule, FormsModule, SidebarComponent],
  templateUrl: './users.html',
  styleUrl: './users.css'
})
export class UsersComponent implements OnInit {

  users: User[] = [];
  showModal: boolean = false;
  isEditing: boolean = false;
  alertMessage: string = '';
  alertType: string = '';
  totalAdmins: number = 0;
  totalCashiers: number = 0;
  totalDoormen: number = 0;
  currentUser: RegisterRequest = this.emptyUser();
  editingId: number = 0;

  // Filtros
  selectedRole: string = 'TODOS';
  searchText: string = '';

  constructor(
    private userService: UserService,
    private authService: AuthService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadUsers();
  }

  loadUsers(): void {
    this.userService.getAll().subscribe({
      next: (data) => {
        this.users = data;
        this.totalAdmins = data.filter(
          u => u.role === 'ROLE_ADMIN').length;
        this.totalCashiers = data.filter(
          u => u.role === 'ROLE_CASHIER').length;
        this.totalDoormen = data.filter(
          u => u.role === 'ROLE_DOORMAN').length;
        this.cdr.detectChanges();
      },
      error: () => this.showAlert('Error al cargar usuarios', 'danger')
    });
  }

  get filteredUsers(): User[] {
    return this.users.filter(user => {
      const matchRole = this.selectedRole === 'TODOS' ||
        user.role === this.selectedRole;
      const matchSearch = !this.searchText ||
        user.username.toLowerCase().includes(
          this.searchText.toLowerCase()) ||
        user.email.toLowerCase().includes(
          this.searchText.toLowerCase());
      return matchRole && matchSearch;
    });
  }

  emptyUser(): RegisterRequest {
    return {
      username: '', email: '', password: '', role: 'ROLE_CASHIER'
    };
  }

  openModal(): void {
    this.isEditing = false;
    this.editingId = 0;
    this.currentUser = this.emptyUser();
    this.showModal = true;
  }

  editUser(user: User): void {
    this.isEditing = true;
    this.editingId = user.id;
    this.currentUser = {
      username: user.username,
      email: user.email,
      password: '',
      role: user.role
    };
    this.showModal = true;
  }

  closeModal(): void {
    this.showModal = false;
  }

  saveUser(): void {
    if (!this.currentUser.email) {
      this.showAlert('El email es obligatorio', 'danger');
      return;
    }

    if (!this.isEditing && !this.currentUser.password) {
      this.showAlert('La contraseña es obligatoria', 'danger');
      return;
    }

    if (this.isEditing) {
      this.userService.update(this.editingId, this.currentUser).subscribe({
        next: () => {
          this.showAlert('Usuario actualizado correctamente', 'success');
          this.closeModal();
          this.loadUsers();
        },
        error: () => this.showAlert('Error al actualizar usuario', 'danger')
      });
    } else {
      this.userService.register(this.currentUser).subscribe({
        next: () => {
          this.showAlert('Usuario creado correctamente', 'success');
          this.closeModal();
          this.loadUsers();
        },
        error: () => this.showAlert('Error al crear usuario', 'danger')
      });
    }
  }

  deleteUser(user: User): void {
    if (user.username === this.authService.getUsername()) {
      this.showAlert(
        'No puedes eliminar tu propio usuario', 'danger');
      return;
    }
    if (!confirm(`¿Eliminar al usuario ${user.username}?`)) return;
    this.userService.delete(user.id).subscribe({
      next: () => {
        this.showAlert('Usuario eliminado correctamente', 'success');
        this.loadUsers();
      },
      error: () => this.showAlert('Error al eliminar usuario', 'danger')
    });
  }

  getAvatar(username: string): string {
    return username.charAt(0).toUpperCase();
  }

  getBadgeClass(role: string): string {
    const badges: { [key: string]: string } = {
      'ROLE_ADMIN':   'badge-primary',
      'ROLE_CASHIER': 'badge-info',
      'ROLE_DOORMAN': 'badge-warning',
      'ROLE_CLIENT':  'badge-success'
    };
    return badges[role] || 'badge-info';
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