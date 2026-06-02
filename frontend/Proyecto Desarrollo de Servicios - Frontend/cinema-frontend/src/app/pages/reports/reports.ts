import { Component, OnInit, OnDestroy, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SidebarComponent } from '../../shared/sidebar/sidebar';
import { SaleService } from '../../core/services/sale.service';
import { MovieService } from '../../core/services/movie.service';
import { TicketService } from '../../core/services/ticket.service';
import { SnackService } from '../../core/services/snack.service';
import { UserService } from '../../core/services/user.service';
import { Sale } from '../../models/sale.model';
import { forkJoin, Subscription } from 'rxjs';
import jsPDF from 'jspdf';

@Component({
  selector: 'app-reports',
  standalone: true,
  imports: [CommonModule, FormsModule, SidebarComponent],
  templateUrl: './reports.html',
  styleUrl: './reports.css'
})
export class ReportsComponent implements OnInit, OnDestroy {

  private sub!: Subscription;

  // Resumen general
  totalRevenue: number = 0;
  totalSales: number = 0;
  totalTicketsSold: number = 0;
  totalSnackOrders: number = 0;
  totalUsers: number = 0;
  totalMovies: number = 0;

  // Películas más vendidas
  topMovies: { title: string; count: number; revenue: number }[] = [];

  // Productos más vendidos
  topSnacks: { name: string; quantity: number }[] = [];

  // Ventas por tipo
  ticketSales: number = 0;
  snackSales: number = 0;
  mixedSales: number = 0;

  // Últimas ventas
  recentSales: Sale[] = [];

  loading: boolean = true;
  generatingPdf: boolean = false;
  reportDate: string = '';

  constructor(
    private saleService: SaleService,
    private movieService: MovieService,
    private ticketService: TicketService,
    private snackService: SnackService,
    private userService: UserService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.reportDate = new Date().toLocaleDateString('es-PE', {
      year: 'numeric',
      month: 'long',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
    this.loadReports();
  }

  ngOnDestroy(): void {
    // Evitamos fugas de memoria (Memory Leaks)
    if (this.sub) {
      this.sub.unsubscribe();
    }
  }

  loadReports(): void {
    this.sub = forkJoin({
      summary: this.saleService.getSummary(),
      sales: this.saleService.getAll(),
      tickets: this.ticketService.getAll(),
      snackOrders: this.snackService.getAllOrders(),
      users: this.userService.getAll(),
      movies: this.movieService.getAll()
    }).subscribe({
      next: (data) => {
        // Validación defensiva contra valores nulos/indefinidos
        this.totalRevenue = data.summary?.totalRevenue || 0;
        this.totalSales = data.summary?.totalSales || 0;
        this.totalTicketsSold = data.tickets?.length || 0;
        this.totalSnackOrders = data.snackOrders?.length || 0;
        this.totalUsers = data.users?.length || 0;
        this.totalMovies = data.movies?.length || 0;

        const salesList = data.sales || [];
        this.recentSales = salesList.slice(0, 10);

        this.ticketSales = salesList.filter(s => s.saleType === 'TICKET').length;
        this.snackSales = salesList.filter(s => s.saleType === 'SNACK').length;
        this.mixedSales = salesList.filter(s => s.saleType === 'MIXED').length;

        // Películas más vendidas
        const movieCount: { [key: string]: { count: number; revenue: number } } = {};
        const activeTickets = (data.tickets || []).filter(t => t.status === 'ACTIVE');

        activeTickets.forEach(ticket => {
          if (ticket.movieTitle) {
            if (!movieCount[ticket.movieTitle]) {
              movieCount[ticket.movieTitle] = { count: 0, revenue: 0 };
            }
            movieCount[ticket.movieTitle].count++;
            // Evitamos NaN forzando una evaluación numérica segura
            movieCount[ticket.movieTitle].revenue += Number(ticket.price || 0);
          }
        });

        this.topMovies = Object.entries(movieCount)
          .map(([title, itemData]) => ({
            title,
            count: itemData.count,
            revenue: itemData.revenue
          }))
          .sort((a, b) => b.count - a.count)
          .slice(0, 5);

        // Productos más solicitados
        const snackCount: { [key: string]: number } = {};
        (data.snackOrders || []).forEach(order => {
          if (order.items) {
            order.items.forEach(item => {
              if (item.productName) {
                if (!snackCount[item.productName]) {
                  snackCount[item.productName] = 0;
                }
                snackCount[item.productName] += Number(item.quantity || 0);
              }
            });
          }
        });

        this.topSnacks = Object.entries(snackCount)
          .map(([name, quantity]) => ({ name, quantity }))
          .sort((a, b) => b.quantity - a.quantity)
          .slice(0, 5);

        this.loading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Error cargando reportes:', err);
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  async generatePdf(): Promise<void> {
    this.generatingPdf = true;
    this.cdr.detectChanges();

    try {
      const pdf = new jsPDF('p', 'mm', 'a4');
      const pageW = pdf.internal.pageSize.getWidth();
      const pageH = pdf.internal.pageSize.getHeight();
      const margin = 20;
      const contentW = pageW - margin * 2;
      let y = margin;

      // ===== COLORES =====
      const red: [number, number, number] = [227, 0, 27];
      const dark: [number, number, number] = [30, 30, 30];
      const gray: [number, number, number] = [100, 100, 100];
      const lightGray: [number, number, number] = [240, 240, 240];
      const white: [number, number, number] = [255, 255, 255];
      const silver: [number, number, number] = [150, 150, 150];

      // ===== HELPER =====
      const addPage = () => {
        pdf.addPage();
        y = margin;
        pdf.setFillColor(...red);
        pdf.rect(0, 0, pageW, 12, 'F');
        pdf.setTextColor(...white);
        pdf.setFontSize(8);
        pdf.setFont('helvetica', 'bold');
        pdf.text('CINESYSTEM — Reporte General', margin, 8);
        pdf.text(this.reportDate, pageW - margin, 8, { align: 'right' });
        y = 20;
      };

      const checkPage = (needed: number) => {
        if (y + needed > pageH - margin) addPage();
      };

      // ===== HEADER PRINCIPAL =====
      pdf.setFillColor(...red);
      pdf.rect(0, 0, pageW, 45, 'F');

      pdf.setTextColor(...white);
      pdf.setFontSize(24);
      pdf.setFont('helvetica', 'bold');
      pdf.text('CINESYSTEM', margin, 22);

      pdf.setFontSize(11);
      pdf.setFont('helvetica', 'normal');
      pdf.text('Reporte General del Sistema', margin, 30);

      pdf.setFontSize(9);
      pdf.setTextColor(255, 200, 200);
      pdf.text(`Generado: ${this.reportDate}`, margin, 38);

      pdf.setTextColor(...white);
      pdf.setFontSize(18);
      pdf.setFont('helvetica', 'bold');
      pdf.text(`S/ ${Number(this.totalRevenue).toFixed(2)}`, pageW - margin, 22, { align: 'right' });
      pdf.setFontSize(9);
      pdf.setFont('helvetica', 'normal');
      pdf.text('Ingresos Totales', pageW - margin, 30, { align: 'right' });

      y = 55;

      // ===== STATS GRID =====
      pdf.setTextColor(...dark);
      pdf.setFontSize(13);
      pdf.setFont('helvetica', 'bold');
      pdf.text('Resumen General', margin, y);
      y += 8;

      const stats = [
        { label: 'Total Ventas', value: String(this.totalSales) },
        { label: 'Boletos Vendidos', value: String(this.totalTicketsSold) },
        { label: 'Órdenes Dulcería', value: String(this.totalSnackOrders) },
        { label: 'Usuarios', value: String(this.totalUsers) },
        { label: 'Películas', value: String(this.totalMovies) },
        { label: 'Ingresos', value: `S/ ${Number(this.totalRevenue).toFixed(2)}` }
      ];

      const statW = contentW / 3;
      const statH = 20;

      stats.forEach((stat, i) => {
        const col = i % 3;
        const row = Math.floor(i / 3);
        const x = margin + col * statW;
        const sy = y + row * (statH + 4);

        pdf.setFillColor(...lightGray);
        pdf.roundedRect(x, sy, statW - 3, statH, 2, 2, 'F');

        pdf.setFillColor(...red);
        pdf.rect(x, sy, 3, statH, 'F');

        pdf.setTextColor(...dark);
        pdf.setFontSize(12);
        pdf.setFont('helvetica', 'bold');
        pdf.text(stat.value, x + 8, sy + 8);

        pdf.setFontSize(8);
        pdf.setFont('helvetica', 'normal');
        pdf.setTextColor(...gray);
        pdf.text(stat.label, x + 8, sy + 15);
      });

      y += (Math.ceil(stats.length / 3)) * (statH + 4) + 10;

      // ===== VENTAS POR TIPO =====
      checkPage(50);
      pdf.setTextColor(...dark);
      pdf.setFontSize(13);
      pdf.setFont('helvetica', 'bold');
      pdf.text('Ventas por Tipo', margin, y);
      y += 8;

      const salesTypes = [
        { label: 'Solo Boletos', value: this.ticketSales, color: [23, 162, 184] as [number, number, number] },
        { label: 'Solo Dulcería', value: this.snackSales, color: [255, 193, 7] as [number, number, number] },
        { label: 'Mixtas', value: this.mixedSales, color: red }
      ];

      const totalSalesTypes = this.ticketSales + this.snackSales + this.mixedSales;

      salesTypes.forEach(type => {
        checkPage(14);
        const pct = totalSalesTypes > 0 ? (type.value / totalSalesTypes) * 100 : 0;
        const barW = (contentW - 65) * (pct / 100);

        pdf.setFontSize(9);
        pdf.setFont('helvetica', 'normal');
        pdf.setTextColor(...gray);
        pdf.text(type.label, margin, y + 5);
        pdf.text(String(type.value), margin + 55, y + 5);

        pdf.setFillColor(...lightGray);
        pdf.roundedRect(margin + 65, y, contentW - 65, 8, 2, 2, 'F');

        if (barW > 0) {
          pdf.setFillColor(...type.color);
          pdf.roundedRect(margin + 65, y, barW, 8, 2, 2, 'F');
        }

        pdf.setTextColor(...gray);
        pdf.setFontSize(8);
        pdf.text(`${pct.toFixed(1)}%`, pageW - margin, y + 6, { align: 'right' });

        y += 13;
      });

      y += 6;

      // ===== PELÍCULAS MÁS VENDIDAS =====
checkPage(60);
pdf.setTextColor(...dark);
pdf.setFontSize(13);
pdf.setFont('helvetica', 'bold');
pdf.text('Películas más Vendidas', margin, y);
y += 8;

if (this.topMovies.length === 0) {
  pdf.setFontSize(9);
  pdf.setTextColor(...gray);
  pdf.text('Sin datos disponibles', margin, y);
  y += 10;
} else {
  this.topMovies.forEach((movie, i) => {
  checkPage(16);
  const maxCount = this.topMovies[0]?.count || 1;
  
  // Mantenemos tu barra larga original (ocupa casi todo el contentW)
  const maxBarWidthAvailable = contentW - 14; 
  const barW = maxBarWidthAvailable * (movie.count / maxCount);

  // Contenedor gris principal
  pdf.setFillColor(...lightGray);
  pdf.roundedRect(margin, y, contentW, 14, 2, 2, 'F');

  // Badge numérico (1, 2, 3...)
  pdf.setFillColor(...red);
  pdf.setTextColor(...white);
  pdf.setFontSize(9);
  pdf.setFont('helvetica', 'bold');
  pdf.roundedRect(margin, y, 10, 14, 2, 2, 'F');
  pdf.text(`${i + 1}`, margin + 3, y + 9);

  // Título de la película
  pdf.setTextColor(...dark);
  pdf.setFont('helvetica', 'normal');
  pdf.text(movie.title, margin + 14, y + 9);

  // ==========================================
  // UBICACIÓN DE TEXTOS EN LA LÍNEA SUPERIOR (y + 6)
  // ==========================================
  pdf.setFontSize(8);
  
  // 1. Monto S/ pegado al margen derecho
  pdf.setTextColor(...red);
  pdf.setFont('helvetica', 'bold');
  pdf.text(`S/ ${Number(movie.revenue).toFixed(2)}`, pageW - margin - 2, y + 6, { align: 'right' });

  // 2. Cantidad de boletos al lado izquierdo del monto (desplazado 22mm para que no se encima)
  pdf.setTextColor(...gray);
  pdf.setFont('helvetica', 'normal');
  pdf.text(`${movie.count} boleto(s)`, pageW - margin - 22, y + 6, { align: 'right' });

  // ==========================================
  // DIBUJO DE LA BARRA LARGA ORIGINAL (y + 10)
  // ==========================================
  pdf.setFillColor(220, 220, 220);
  pdf.roundedRect(margin + 14, y + 10, maxBarWidthAvailable, 2, 1, 1, 'F');
  
  if (barW > 0) {
    pdf.setFillColor(...red);
    pdf.roundedRect(margin + 14, y + 10, barW, 2, 1, 1, 'F');
  }

  y += 18;
});
}
      y += 6;

      // ===== PRODUCTOS MÁS SOLICITADOS =====
      checkPage(60);
      pdf.setTextColor(...dark);
      pdf.setFontSize(13);
      pdf.setFont('helvetica', 'bold');
      pdf.text('Productos más Solicitados', margin, y);
      y += 8;

      if (this.topSnacks.length === 0) {
        pdf.setFontSize(9);
        pdf.setTextColor(...gray);
        pdf.text('Sin datos disponibles', margin, y);
        y += 10;
      } else {
        this.topSnacks.forEach((snack, i) => {
          checkPage(16);
          const maxQty = this.topSnacks[0]?.quantity || 1;
          
          const maxBarWidthAvailable = contentW - 14;
          const barW = maxBarWidthAvailable * (snack.quantity / maxQty);

          pdf.setFillColor(...lightGray);
          pdf.roundedRect(margin, y, contentW, 14, 2, 2, 'F');

          pdf.setFillColor(...silver);
          pdf.setTextColor(...white);
          pdf.setFontSize(9);
          pdf.setFont('helvetica', 'bold');
          pdf.roundedRect(margin, y, 10, 14, 2, 2, 'F');
          pdf.text(`${i + 1}`, margin + 3, y + 9);

          pdf.setTextColor(...dark);
          pdf.setFont('helvetica', 'normal');
          pdf.text(snack.name, margin + 14, y + 9);

          pdf.setTextColor(...gray);
          pdf.setFontSize(8);
          pdf.text(`${snack.quantity} unidad(es)`, pageW - margin, y + 9, { align: 'right' });

          pdf.setFillColor(220, 220, 220);
          pdf.roundedRect(margin + 14, y + 10, maxBarWidthAvailable, 2, 1, 1, 'F');
          
          // Corrección: Validamos barW seguro
          if (barW > 0) {
            pdf.setFillColor(...silver);
            pdf.roundedRect(margin + 14, y + 10, barW, 2, 1, 1, 'F');
          }

          y += 18;
        });
      }

      y += 6;

      // ===== ÚLTIMAS VENTAS =====
      checkPage(60);
      pdf.setTextColor(...dark);
      pdf.setFontSize(13);
      pdf.setFont('helvetica', 'bold');
      pdf.text('Últimas Ventas', margin, y);
      y += 8;

      // Cabecera tabla
      pdf.setFillColor(...dark);
      pdf.rect(margin, y, contentW, 8, 'F');
      pdf.setTextColor(...white);
      pdf.setFontSize(8);
      pdf.setFont('helvetica', 'bold');
      pdf.text('ID', margin + 2, y + 5.5);
      pdf.text('Cliente', margin + 16, y + 5.5);
      pdf.text('Tipo', margin + 70, y + 5.5);
      pdf.text('Estado', margin + 100, y + 5.5);
      pdf.text('Fecha', margin + 130, y + 5.5);
      pdf.text('Total', pageW - margin - 2, y + 5.5, { align: 'right' });
      y += 8;

      this.recentSales.forEach((sale, i) => {
        checkPage(8);
        if (i % 2 === 0) {
          pdf.setFillColor(248, 248, 248);
          pdf.rect(margin, y, contentW, 7, 'F');
        }

        pdf.setTextColor(...dark);
        pdf.setFontSize(8);
        pdf.setFont('helvetica', 'normal');
        pdf.text(`#${sale.id}`, margin + 2, y + 5);
        
        const username = sale.username ? sale.username.substring(0, 18) : 'Anónimo';
        pdf.text(username, margin + 16, y + 5);

        pdf.setTextColor(...red);
        pdf.text(sale.saleType || 'MIXED', margin + 70, y + 5);

        pdf.setTextColor(sale.status === 'COMPLETED' ? 40 : 220, sale.status === 'COMPLETED' ? 167 : 53, sale.status === 'COMPLETED' ? 69 : 69);
        pdf.text(sale.status || 'PENDING', margin + 100, y + 5);

        pdf.setTextColor(...gray);
        const date = sale.createdAt ? new Date(sale.createdAt) : new Date();
        pdf.text(
          `${date.getDate().toString().padStart(2, '0')}/` +
          `${(date.getMonth() + 1).toString().padStart(2, '0')}/` +
          `${date.getFullYear()}`,
          margin + 130, y + 5
        );

        pdf.setTextColor(...dark);
        pdf.setFont('helvetica', 'bold');
        
        // Corrección: Forzar formateo numérico seguro al total de la lista
        pdf.text(`S/ ${Number(sale.total || 0).toFixed(2)}`, pageW - margin - 2, y + 5, { align: 'right' });

        y += 7;
      });

      if (this.recentSales.length === 0) {
        pdf.setFontSize(9);
        pdf.setTextColor(...gray);
        pdf.text('Sin ventas registradas', margin, y + 5);
        y += 10;
      }

      // ===== FOOTER EN TODAS LAS PÁGINAS =====
      const totalPages = (pdf as any).internal.getNumberOfPages();
      for (let p = 1; p <= totalPages; p++) {
        pdf.setPage(p);
        pdf.setFillColor(...lightGray);
        pdf.rect(0, pageH - 12, pageW, 12, 'F');
        pdf.setTextColor(...gray);
        pdf.setFontSize(7);
        pdf.setFont('helvetica', 'normal');
        pdf.text('CINESYSTEM — Sistema de Gestión de Cine', margin, pageH - 5);
        pdf.text(`Página ${p} de ${totalPages}`, pageW - margin, pageH - 5, { align: 'right' });
      }

      const fileName = `reporte-cinesystem-${new Date().toISOString().slice(0, 10)}.pdf`;
      pdf.save(fileName);

    } catch (error) {
      console.error('Error generando PDF:', error);
    } finally {
      this.generatingPdf = false;
      this.cdr.detectChanges();
    }
  }

  getBarWidth(value: number, max: number): string {
    if (max === 0) return '0%';
    return `${(value / max) * 100}%`;
  }

  getSaleTypeBadge(type: string): string {
    const badges: { [key: string]: string } = {
      'TICKET': 'badge-info',
      'SNACK':  'badge-warning',
      'MIXED':  'badge-primary'
    };
    return badges[type] || 'badge-info';
  }
}