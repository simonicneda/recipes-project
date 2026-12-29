import {
  Injectable,
  inject,
  effect,
  signal
} from '@angular/core';

import { Subject } from 'rxjs';
import { AuthService } from '../auth/auth.service';
import { NotificationDTO } from './notification.model';
import { environment } from '../../env/environment';

interface WebSocketMessage {
  type: string;
  notification?: NotificationDTO;
}

@Injectable({
  providedIn: 'root'
})
export class NotificationWebSocketService {

  private readonly authService = inject(AuthService);

  private socket: WebSocket | null = null;

  private reconnectTimer: ReturnType<typeof setTimeout> | null = null;

  private reconnectAttempts = 0;

  private readonly connectedState = signal(false);

  readonly connected = this.connectedState.asReadonly();

  private readonly notificationSubject =
    new Subject<NotificationDTO>();

  readonly notificationReceived$ =
    this.notificationSubject.asObservable();

  constructor() {

    effect((onCleanup) => {

      const session = this.authService.session();

      if (!session?.token) {
        this.disconnect();
        return;
      }

      this.connect(session.token);

      onCleanup(() => {
        this.disconnect();
      });

    });
  }

  private connect(token: string): void {

    if (
      this.socket?.readyState === WebSocket.OPEN ||
      this.socket?.readyState === WebSocket.CONNECTING
    ) {
      return;
    }

    const url = new URL(
      '/ws/notifications',
      environment.apiHost
    );

    url.protocol = url.protocol === 'https:' ? 'wss:' : 'ws:';

    const socket = new WebSocket(url.toString());

    this.socket = socket;

    socket.onopen = () => {

      if (this.socket !== socket) {
        return;
      }

      if (this.authService.session()?.token !== token) {
        socket.close();
        return;
      }

      socket.send(token);
    };

    socket.onmessage = (event) => {

      if (
        this.socket !== socket ||
        this.authService.session()?.token !== token
      ) {
        return;
      }

      this.handleMessage(event.data);
    };

    socket.onerror = () => {

      if (this.socket === socket) {
        this.connectedState.set(false);
      }
    };

    socket.onclose = (event) => {

      if (this.socket !== socket) {
        return;
      }

      this.socket = null;

      this.connectedState.set(false);

      if (
        event.code !== 1008 &&
        this.authService.session()?.token === token
      ) {
        this.scheduleReconnect(token);
      }
    };
  }

  private handleMessage(data: string): void {

    try {

      const message: WebSocketMessage = JSON.parse(data);

      if (message.type === 'CONNECTED') {

        this.connectedState.set(true);

        this.reconnectAttempts = 0;

        return;
      }

      if (
        message.type === 'NOTIFICATION' &&
        message.notification &&
        this.connectedState()
      ) {

        this.notificationSubject.next(
          message.notification
        );
      }

    } catch {

      console.warn(
        'Primljena je neispravna WebSocket poruka.'
      );
    }
  }

  private scheduleReconnect(token: string): void {

    if (this.reconnectTimer !== null) {
      return;
    }

    const delay = Math.min(
      3000 * Math.pow(2, this.reconnectAttempts),
      30000
    );

    this.reconnectAttempts++;

    this.reconnectTimer = setTimeout(() => {

      this.reconnectTimer = null;

      if (this.authService.session()?.token === token) {
        this.connect(token);
      }

    }, delay);
  }

  private disconnect(): void {

    if (this.reconnectTimer !== null) {

      clearTimeout(this.reconnectTimer);

      this.reconnectTimer = null;
    }

    const socket = this.socket;

    this.socket = null;

    if (socket) {

      socket.onopen = null;
      socket.onmessage = null;
      socket.onerror = null;
      socket.onclose = null;

      socket.close();
    }

    this.connectedState.set(false);

    this.reconnectAttempts = 0;
  }
}
