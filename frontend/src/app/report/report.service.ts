import { HttpClient} from "@angular/common/http";
import {inject,Injectable} from "@angular/core";
import { CreateReportDTO, ReportDTO } from "./report.model";
import { Observable} from "rxjs";

@Injectable({providedIn:'root'})
export class ReportService{
    private http=inject(HttpClient);
    private apiurl='http://localhost:8080/api/reports';
    
    createReport(dto:CreateReportDTO):Observable<string>{
        return this.http.post(this.apiurl,dto,{responseType:'text'});
    }

    getMyReports(reporterId:number):Observable<ReportDTO[]>{
        return this.http.get<ReportDTO[]>(this.apiurl+'/my',{params:{"reporterId":reporterId}});
    }

    withdrawReport(reportId: number, reporterId: number): Observable<string> {
    return this.http.patch(this.apiurl+'/'+reportId+'/withdraw',null,
        {
            params: { reporterId: reporterId },
            responseType: 'text'
        }
    );
    }

    getAllReports():Observable<ReportDTO[]>{
        return this.http.get<ReportDTO[]>(this.apiurl+'/admin');
    }

    acceptReport(reportId: number): Observable<string> {
        return this.http.patch(this.apiurl+'/'+reportId+'/accept',null,
            { responseType: 'text' }
        );
    }

    rejectReport(reportId: number, reason: string): Observable<string> {
        return this.http.patch(this.apiurl+'/'+reportId+'/reject',
            { rejectionReason: reason },
            { responseType: 'text' }
        );
    }

}
