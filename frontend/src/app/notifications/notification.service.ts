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
    return this.http.get<NotificationDTO[]>(this.apiUrl);
  }

  updateReadStatus(
    id: number,
    read: boolean
  ): Observable<NotificationDTO> {

    return this.http.patch<NotificationDTO>(
      `${this.apiUrl}/${id}/read-status`,
      null,
      {
        params: { read }
      }
    );
  }
}
