import { Component, inject, OnInit, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { NotificationService } from './notification.service';
import { NotificationDTO } from './notification.model';

@Component({
  selector: 'app-notifications',
  standalone: true,
  imports: [DatePipe],
  templateUrl: './notifications.html',
  styleUrl: './notifications.css'
})
export class Notifications implements OnInit {

  private readonly notificationService =
    inject(NotificationService);

  notifications = signal<NotificationDTO[]>([]);

  loading = signal(false);

  errorMessage = signal('');

  ngOnInit(): void {
    this.loadNotifications();
  }

  loadNotifications(): void {

    this.loading.set(true);
    this.errorMessage.set('');

    this.notificationService.getNotifications().subscribe({

      next: (data) => {
        this.notifications.set(data);
        this.loading.set(false);
      },

      error: () => {
        this.errorMessage.set(
          'Došlo je do greške prilikom učitavanja notifikacija.'
        );

        this.loading.set(false);
      }

    });
  }
}
