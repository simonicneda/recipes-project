import {
  Component,
  inject,
  signal,
  computed
} from '@angular/core';
import { ReportService } from '../report/report.service';
import { DatePipe } from '@angular/common';
import { AuthService } from '../auth/auth.service';
import { ReportDTO } from '../report/report.model';

import {
  ActivatedRoute,
  RouterLink
} from '@angular/router';

import {
  takeUntilDestroyed
} from '@angular/core/rxjs-interop';

@Component({
  selector: 'app-my-reports',
  standalone: true,
  imports: [DatePipe, RouterLink],
  styleUrl: './my-reports.css',
  templateUrl: './my-reports.html',
})
export class MyReports {
  private reportService=inject(ReportService);
  private authService = inject(AuthService);

  protected readonly reports = signal<ReportDTO[]>([]);
  private readonly route = inject(ActivatedRoute);

  protected readonly notificationReportId =
    signal<number | null>(null);

  protected readonly visibleReports = computed(() => {

    const reportId = this.notificationReportId();

    if (reportId === null) {
      return this.reports();
    }

    return this.reports().filter(
      report => report.id === reportId
    );
  });
  protected readonly isLoading = signal(true);
  protected readonly errorMessage = signal('');
  protected readonly isAdmin=signal(false);

  protected readonly rejectingReportId = signal<number | null>(null);
  protected readonly rejectionReason = signal('');

  constructor() {

    this.route.paramMap
      .pipe(takeUntilDestroyed())
      .subscribe(params => {

        const id = params.get('id');

        this.notificationReportId.set(
          id === null ? null : Number(id)
        );

        this.cancelReject();

        this.loadReports();
      });
  }

  private loadReports(): void {
    const session=this.authService.session();
    if(!session){
      this.errorMessage.set("Morate biti ulogovani");
      this.isLoading.set(false);
      return;
    }

    this.isAdmin.set(session.role==='ADMIN');

    const req=session.role==='ADMIN' ? this.reportService.getAllReports()
      :this.reportService.getMyReports(session.id);

    req.subscribe({
      next:(reports)=>{
        this.reports.set(reports);
        this.isLoading.set(false);
      },
      error:()=>{
        this.errorMessage.set("Greska pri ucitavanju");
        this.isLoading.set(false);
      }
    });
  }

  protected withdrawReport(reportId: number): void {
    const session = this.authService.session();
    if (!session) {
        this.errorMessage.set('Morate biti ulogovani.');
        return;
    }

    this.reportService.withdrawReport(reportId, session.id).subscribe({
        next: () => {
            this.reports.update(reports =>
              reports.map(report =>report.id === reportId ? { ...report, status: 'WITHDRAWN' } : report)
            );
        },
        error: (error) => {
            this.errorMessage.set(
                error.error || 'Greška pri povlačenju prijave.'
            );
        }
    });
  }

  protected acceptReport(reportId: number): void {
    this.reportService.acceptReport(reportId).subscribe({
        next: () => {
            this.reports.update(reports =>reports.map(report =>
                  report.id === reportId ? { ...report, status: 'ACCEPTED' } : report
                )
            );
        },
        error: (error) => {
            this.errorMessage.set(
                error.error || 'Greska pri prihvatanju prijave.'
            );
        }
    });
  }

  protected showRejectForm(reportId: number): void {
    this.rejectingReportId.set(reportId);
    this.rejectionReason.set('');
  }

  protected cancelReject(): void {
    this.rejectingReportId.set(null);
    this.rejectionReason.set('');
  }

  protected onReasonInput(event: Event): void {
    const target = event.target as HTMLTextAreaElement;
    this.rejectionReason.set(target.value);
  }

  protected rejectReport(reportId: number): void {
    const reason = this.rejectionReason().trim();
    //console.log('Uneti razlog:', reason);

    if (!reason) {
        //this.errorMessage.set('Morate uneti razlog odbijanja.');
        return;
    }

    this.errorMessage.set('');

    this.reportService.rejectReport(reportId, reason).subscribe({
        next: () => {
            this.reports.update(reports =>
                reports.map(report =>
                    report.id === reportId
                        ? { ...report, status: 'REJECTED' }
                        : report
                )
            );

            this.cancelReject();
        },
        error: (error) => {
            console.error('Greška pri odbijanju:', error);

            this.errorMessage.set(
                error.error || 'Greška pri odbijanju prijave.'
            );
        }
    });
  }



  protected getStatusLabel(status: string): string {
      switch (status) {
          case 'NEW': return 'Na čekanju';
          case 'ACCEPTED': return 'Prihvaćena';
          case 'REJECTED': return 'Odbijena';
          case 'WITHDRAWN': return 'Povučena';
          default: return status;
      }
  }

  protected getContentTypeLabel(contentType: string): string {
      switch (contentType) {
          case 'RECIPE': return 'Recept';
          case 'PHOTO': return 'Fotografija';
          case 'COMMENT': return 'Komentar';
          default: return contentType;
      }
  }
}
