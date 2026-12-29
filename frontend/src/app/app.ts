import { Component, inject, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { Navbar } from './navbar/navbar';
import {
  NotificationWebSocketService
} from './notifications/notification-websocket.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, Navbar],
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {

  protected readonly title = signal('frontend');

  protected readonly notificationWebSocket =
    inject(NotificationWebSocketService);

}
