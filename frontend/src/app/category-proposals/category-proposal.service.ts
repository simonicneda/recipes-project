import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  CategoryProposal,
  CreateCategoryProposal,
  CategoryDecision
} from './category-proposal.model';

@Injectable({
  providedIn: 'root'
})
export class CategoryProposalService {

  private readonly apiUrl = '/api/category-proposals';

  constructor(private http: HttpClient) {}

  createProposal(
    proposal: CreateCategoryProposal
  ): Observable<CategoryProposal> {
    return this.http.post<CategoryProposal>(
      this.apiUrl,
      proposal
    );
  }

  getMyProposals(): Observable<CategoryProposal[]> {
    return this.http.get<CategoryProposal[]>(
      this.apiUrl + '/mine'
    );
  }

  getAllProposals(): Observable<CategoryProposal[]> {
    return this.http.get<CategoryProposal[]>(
      this.apiUrl
    );
  }

  processProposal(
    id: number,
    decision: CategoryDecision
  ): Observable<CategoryProposal> {
    return this.http.patch<CategoryProposal>(
      this.apiUrl + '/' + id,
      decision
    );
  }
}
