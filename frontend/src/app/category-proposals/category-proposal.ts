import {
  Component,
  inject,
  OnInit,
  signal
} from '@angular/core';

import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';

import { AuthService } from '../auth/auth.service';
import { CategoryProposalService } from './category-proposal.service';

import {
  CategoryProposal,
  CategoryProposalStatus,
  CategoryDecision,
  CreateCategoryProposal
} from './category-proposal.model';

import {
  ActivatedRoute,
  RouterLink
} from '@angular/router';

import {
  takeUntilDestroyed
} from '@angular/core/rxjs-interop';

@Component({
  selector: 'app-category-proposals',
  standalone: true,
  imports: [FormsModule, DatePipe, RouterLink],
  templateUrl: './category-proposal.html',
  styleUrl: './category-proposal.css'
})
export class CategoryProposals implements OnInit {

  private readonly route = inject(ActivatedRoute);

  readonly notificationProposalId =
    signal<number | null>(null);

  constructor() {

    this.route.paramMap
      .pipe(takeUntilDestroyed())
      .subscribe(params => {

        const id = params.get('id');

        this.notificationProposalId.set(
          id === null ? null : Number(id)
        );

        this.page = 1;
        this.search = '';

        this.cancelAlternative();
      });
  }

  private readonly proposalService =
    inject(CategoryProposalService);

  private readonly authService = inject(AuthService);

  readonly session = this.authService.session;

  readonly proposals = signal<CategoryProposal[]>([]);

  readonly loading = signal(false);
  readonly saving = signal(false);

  readonly error = signal('');
  readonly success = signal('');

  ingredientName = '';
  proposedName = '';
  explanation = '';

  alternativeCategory = '';
  selectedProposalId: number | null = null;

  search = '';
  ascending = false;

  page = 1;
  readonly pageSize = 5;

  ngOnInit(): void {
    this.loadProposals();
  }

  get isAdmin(): boolean {
    return this.session()?.role === 'ADMIN';
  }

  loadProposals(): void {
    this.loading.set(true);
    this.error.set('');

    const request = this.isAdmin
      ? this.proposalService.getAllProposals()
      : this.proposalService.getMyProposals();

    request.subscribe({
      next: (data) => {
        this.proposals.set(data);
        this.page = 1;
        this.loading.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.loading.set(false);
        this.handleError(err);
      }
    });
  }

  submitProposal(): void {
    if (this.saving()) {
      return;
    }

    this.error.set('');
    this.success.set('');

    if (!this.ingredientName.trim() ||
      !this.proposedName.trim()) {

      this.error.set(
        'Naziv namirnice i naziv kategorije su obavezni.'
      );

      return;
    }

    const proposal: CreateCategoryProposal = {
      ingredientName: this.ingredientName.trim(),
      proposedName: this.proposedName.trim(),
      explanation: this.explanation.trim() || null
    };

    this.saving.set(true);

    this.proposalService.createProposal(proposal).subscribe({
      next: (created) => {
        this.proposals.update(
          items => [created, ...items]
        );

        this.ingredientName = '';
        this.proposedName = '';
        this.explanation = '';

        this.search = '';
        this.ascending = false;
        this.page = 1;

        this.success.set('Predlog je uspešno poslat.');
        this.saving.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.saving.set(false);
        this.handleError(err);
      }
    });
  }

  acceptProposal(id: number): void {
    this.processProposal(id, {
      status: 'ACCEPTED'
    });
  }

  rejectProposal(id: number): void {
    this.processProposal(id, {
      status: 'REJECTED'
    });
  }

  openAlternative(id: number): void {
    this.selectedProposalId = id;
    this.alternativeCategory = '';

    this.error.set('');
    this.success.set('');
  }

  cancelAlternative(): void {
    this.selectedProposalId = null;
    this.alternativeCategory = '';
  }

  submitAlternative(proposal: CategoryProposal): void {
    const alternative = this.alternativeCategory.trim();

    if (!alternative) {
      this.error.set('Unesite alternativnu kategoriju.');
      return;
    }

    if (alternative.toLowerCase() ===
      proposal.proposedName.toLowerCase()) {

      this.error.set(
        'Alternativna kategorija mora biti drugačija.'
      );

      return;
    }

    this.processProposal(proposal.id, {
      status: 'ALTERNATIVE',
      alternativeCategory: alternative
    });
  }

  private processProposal(
    id: number,
    decision: CategoryDecision
  ): void {

    if (this.saving()) {
      return;
    }

    this.error.set('');
    this.success.set('');
    this.saving.set(true);

    this.proposalService
      .processProposal(id, decision)
      .subscribe({
        next: (updated) => {

          this.proposals.update(items =>
            items.map(item =>
              item.id === id ? updated : item
            )
          );

          this.cancelAlternative();

          if (decision.status === 'ACCEPTED') {
            this.success.set(
              'Predlog je prihvaćen i kategorija je dodata.'
            );
          } else if (decision.status === 'REJECTED') {
            this.success.set('Predlog je odbijen.');
          } else {
            this.success.set(
              'Alternativna kategorija je predložena.'
            );
          }

          this.saving.set(false);
        },
        error: (err: HttpErrorResponse) => {
          this.saving.set(false);
          this.handleError(err);
        }
      });
  }

  getStatusLabel(status: CategoryProposalStatus): string {
    switch (status) {
      case 'PENDING':
        return 'Na čekanju';

      case 'ACCEPTED':
        return 'Prihvaćen';

      case 'REJECTED':
        return 'Odbijen';

      case 'ALTERNATIVE':
        return 'Predložena alternativa';
    }
  }

  get filteredProposals(): CategoryProposal[] {

    const notificationId =
      this.notificationProposalId();

    if (notificationId !== null) {

      return this.proposals().filter(
        proposal => proposal.id === notificationId
      );
    }

    const query = this.search.trim().toLowerCase();

    return this.proposals()
      .filter(proposal =>
        proposal.ingredientName.toLowerCase().includes(query) ||
        proposal.proposedName.toLowerCase().includes(query) ||
        proposal.author.toLowerCase().includes(query) ||
        this.getStatusLabel(proposal.status)
          .toLowerCase().includes(query)
      )
      .sort((first, second) => {

        const difference =
          new Date(first.createdAt).getTime() -
          new Date(second.createdAt).getTime()
          || first.id - second.id;

        return this.ascending ? difference : -difference;
      });
  }

  get visibleProposals(): CategoryProposal[] {
    const start = (this.page - 1) * this.pageSize;

    return this.filteredProposals.slice(
      start,
      start + this.pageSize
    );
  }

  get totalPages(): number {
    return Math.max(
      1,
      Math.ceil(this.filteredProposals.length / this.pageSize)
    );
  }

  changeSearch(value: string): void {
    this.search = value;
    this.page = 1;
    this.cancelAlternative();
  }

  changeSort(): void {
    this.ascending = !this.ascending;
    this.page = 1;
    this.cancelAlternative();
  }

  previousPage(): void {
    if (this.page > 1) {
      this.page--;
      this.cancelAlternative();
    }
  }

  nextPage(): void {
    if (this.page < this.totalPages) {
      this.page++;
      this.cancelAlternative();
    }
  }

  private handleError(err: HttpErrorResponse): void {
    this.success.set('');

    switch (err.status) {
      case 400:
        this.error.set('Proverite unesene podatke.');
        break;

      case 401:
        this.error.set('Potrebno je da se ponovo prijavite.');
        break;

      case 403:
        this.error.set('Nemate dozvolu za ovu akciju.');
        break;

      case 404:
        this.error.set('Predlog ili korisnik nije pronađen.');
        break;

      case 409:
        this.error.set(
          'Kategorija već postoji ili je predlog već obrađen. ' +
          'Osvežite listu.'
        );
        break;

      default:
        this.error.set(
          'Došlo je do greške. Pokušajte ponovo.'
        );
    }
  }
}
