import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting
} from '@angular/common/http/testing';

import { NotificationService } from './notification.service';
import { NotificationDTO } from './notification.model';

describe('NotificationService', () => {

  let service: NotificationService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        NotificationService,
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });

    service = TestBed.inject(NotificationService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should mark a notification as read', () => {

    const notification: NotificationDTO = {
      id: 1,
      message: 'Dobili ste novu notifikaciju.',
      createdAt: '2026-12-28T12:00:00',
      read: true
    };

    service.updateReadStatus(1, true).subscribe(result => {
      expect(result).toEqual(notification);
      expect(result.read).toBe(true);
    });

    const request = httpMock.expectOne(
      '/api/notifications/1/read-status?read=true'
    );

    expect(request.request.method).toBe('PATCH');
    expect(request.request.body).toBeNull();

    request.flush(notification);
  });

  it('should mark a notification as unread', () => {

    const notification: NotificationDTO = {
      id: 2,
      message: 'Vaš predlog je prihvaćen.',
      createdAt: '2026-12-28T12:00:00',
      read: false
    };

    service.updateReadStatus(2, false).subscribe(result => {
      expect(result).toEqual(notification);
      expect(result.read).toBe(false);
    });

    const request = httpMock.expectOne(
      '/api/notifications/2/read-status?read=false'
    );

    expect(request.request.method).toBe('PATCH');
    expect(request.request.body).toBeNull();

    request.flush(notification);
  });

  it('should return an error if notification does not exist', () => {

    service.updateReadStatus(999, true).subscribe({
      next: () => {
        throw new Error('Expected a 404 error');
      },
      error: error => {
        expect(error.status).toBe(404);
      }
    });

    const request = httpMock.expectOne(
      '/api/notifications/999/read-status?read=true'
    );

    expect(request.request.method).toBe('PATCH');

    request.flush(null, {
      status: 404,
      statusText: 'Not Found'
    });
  });

});
