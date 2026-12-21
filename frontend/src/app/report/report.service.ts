import { HttpClient} from "@angular/common/http";
import {inject,Injectable} from "@angular/core";
import { CreateReportDTO } from "./report.model";
import { Observable} from "rxjs";

@Injectable({providedIn:'root'})
export class ReportService{
    private http=inject(HttpClient);
    private apiurl='http://localhost:8080/api/reports';
    
    createReport(dto:CreateReportDTO):Observable<string>{
        return this.http.post(this.apiurl,dto,{responseType:'text'});
    }
}
