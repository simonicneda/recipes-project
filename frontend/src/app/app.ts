import {
  Component,
  inject,
  signal,
  effect
} from '@angular/core';

import {
  RouterOutlet,
  RouterLink
} from '@angular/router';
import { Navbar } from './navbar/navbar';
import { AuthService } from './auth/auth.service';

import {
  getNotificationLink
} from './notifications/notification-navigation';

import {
  NotificationWebSocketService
} from './notifications/notification-websocket.service';

import {
  NotificationDTO
} from './notifications/notification.model';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, Navbar, RouterLink],
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {

  protected readonly getNotificationLink = getNotificationLink;

  protected readonly title = signal('frontend');

  private readonly authService = inject(AuthService);

  private readonly notificationWebSocket =
    inject(NotificationWebSocketService);

  protected readonly toastNotifications =
    signal<NotificationDTO[]>([]);

  private readonly timers =
    new Map<number, ReturnType<typeof setTimeout>>();

  constructor() {

    effect((onCleanup) => {

      const session = this.authService.session();

      if (!session) {
        this.clearNotifications();
        return;
      }

      const subscription =
        this.notificationWebSocket.notificationReceived$
          .subscribe(notification => {

            if (this.authService.session()?.id === session.id) {
              this.showNotification(notification);
            }

          });

      onCleanup(() => {

        subscription.unsubscribe();

        this.clearNotifications();

      });

    });
  }

  private showNotification(
    notification: NotificationDTO
  ): void {

    if (this.timers.has(notification.id)) {
      return;
    }

    this.toastNotifications.update(notifications => [
      notification,
      ...notifications
    ]);

    const timer = setTimeout(() => {

      this.closeNotification(notification.id);

    }, 5000);

    this.timers.set(notification.id, timer);
  }

  protected closeNotification(id: number): void {

    const timer = this.timers.get(id);

    if (timer !== undefined) {

      clearTimeout(timer);

      this.timers.delete(id);
    }

    this.toastNotifications.update(notifications =>
      notifications.filter(notification =>
        notification.id !== id
      )
    );
  }

  private clearNotifications(): void {

    this.timers.forEach(timer => {
      clearTimeout(timer);
    });

    this.timers.clear();

    this.toastNotifications.set([]);
  }
}
