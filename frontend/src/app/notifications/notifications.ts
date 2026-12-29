import { Component, inject, OnInit, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { NotificationService } from './notification.service';
import { NotificationDTO } from './notification.model';
import {
  NotificationWebSocketService
} from './notification-websocket.service';

import {
  takeUntilDestroyed
} from '@angular/core/rxjs-interop';

import { RouterLink } from '@angular/router';

import {
  getNotificationLink
} from './notification-navigation';

@Component({
  selector: 'app-notifications',
  standalone: true,
  imports: [DatePipe, RouterLink],
  templateUrl: './notifications.html',
  styleUrl: './notifications.css'
})
export class Notifications implements OnInit {

  protected readonly getNotificationLink =
    getNotificationLink;

  private readonly notificationService =
    inject(NotificationService);

  private readonly notificationWebSocket =
    inject(NotificationWebSocketService);

  private readonly receivedDuringLoading =
    new Map<number, NotificationDTO>();

  notifications = signal<NotificationDTO[]>([]);

  loading = signal(false);

  errorMessage = signal('');

  constructor() {

    this.notificationWebSocket.notificationReceived$
      .pipe(takeUntilDestroyed())
      .subscribe(notification => {

        if (this.loading()) {

          this.receivedDuringLoading.set(
            notification.id,
            notification
          );
        }

        this.addNotification(notification);

      });
  }

  private addNotification(
    notification: NotificationDTO
  ): void {

    this.notifications.update(notifications => {

      const alreadyExists = notifications.some(
        item => item.id === notification.id
      );

      if (alreadyExists) {
        return notifications;
      }

      return [notification, ...notifications];

    });

    this.errorMessage.set('');
  }
  statusErrorMessage = signal('');

  updatingNotificationId = signal<number | null>(null);

  ngOnInit(): void {
    this.loadNotifications();
  }

  loadNotifications(): void {

    if (this.loading() || this.updatingNotificationId() !== null) {
      return;
    }
    this.receivedDuringLoading.clear();
    this.loading.set(true);
    this.errorMessage.set('');
    this.statusErrorMessage.set('');

    this.notificationService.getNotifications().subscribe({

      next: (data) => {

        const receivedNotifications = Array.from(
          this.receivedDuringLoading.values()
        );

        const newNotifications =
          receivedNotifications.filter(notification =>
            !data.some(item => item.id === notification.id)
          );

        this.notifications.set([
          ...newNotifications.reverse(),
          ...data
        ]);

        this.receivedDuringLoading.clear();

        this.loading.set(false);
      },

      error: () => {

        if (this.notifications().length === 0) {

          this.errorMessage.set(
            'Došlo je do greške prilikom učitavanja notifikacija.'
          );
        }

        this.receivedDuringLoading.clear();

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
