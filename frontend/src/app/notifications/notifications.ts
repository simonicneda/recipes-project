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

  statusErrorMessage = signal('');

  updatingNotificationId = signal<number | null>(null);

  ngOnInit(): void {
    this.loadNotifications();
  }

  loadNotifications(): void {

    if (this.loading() || this.updatingNotificationId() !== null) {
      return;
    }

    this.loading.set(true);
    this.errorMessage.set('');
    this.statusErrorMessage.set('');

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

  toggleReadStatus(notification: NotificationDTO): void {

    if (this.updatingNotificationId() !== null || this.loading()) {
      return;
    }

    this.updatingNotificationId.set(notification.id);
    this.statusErrorMessage.set('');

    const newReadStatus = !notification.read;

    this.notificationService
      .updateReadStatus(notification.id, newReadStatus)
      .subscribe({

        next: (updatedNotification) => {

          this.notifications.update(notifications =>
            notifications.map(item =>
              item.id === updatedNotification.id
                ? updatedNotification
                : item
            )
          );

          this.updatingNotificationId.set(null);
        },

        error: () => {

          this.statusErrorMessage.set(
            'Promena statusa notifikacije nije uspela. Pokušajte ponovo.'
          );

          this.updatingNotificationId.set(null);
        }

      });
  }
}
