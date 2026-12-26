import { Component, inject, signal } from '@angular/core';
import { ReportService } from '../report/report.service';
import { DatePipe } from '@angular/common';
import { AuthService } from '../auth/auth.service';
import { ReportDTO } from '../report/report.model';

@Component({
  selector: 'app-my-reports',
  standalone: true,
  imports: [DatePipe],
  styleUrl: './my-reports.css',
  templateUrl: './my-reports.html',
})
export class MyReports {
  private reportService=inject(ReportService);
  private authService = inject(AuthService);

  protected readonly reports = signal<ReportDTO[]>([]);
  protected readonly isLoading = signal(true);
  protected readonly errorMessage = signal('');
  protected readonly isAdmin=signal(false);

  constructor() {
      this.loadReports();    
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
 