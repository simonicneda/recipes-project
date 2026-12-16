import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { NotificationDTO } from './notification.model';

@Injectable({
  providedIn: 'root'
})
export class NotificationService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl = '/api/notifications';

  getNotifications(): Observable<NotificationDTO[]> {

    const token = sessionStorage.getItem('notificationToken');

    if (token) {
      return this.http.get<NotificationDTO[]>(
        this.apiUrl,
        {
          headers: {
            Authorization: `Bearer ${token}`
          }
        }
      );
    }

    return this.http.get<NotificationDTO[]>(this.apiUrl);
  }
}
