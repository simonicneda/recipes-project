import {
  Component,
  OnInit,
  inject,
  signal
} from '@angular/core';

import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';

import {
  RecipeType,
  RecipeTypeCategory,
  RecipeTypesService
} from './recipe-types.service';

interface RecipeTypeGroup {
  label: string;
  category: RecipeTypeCategory;
}

@Component({
  selector: 'app-recipe-types',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './recipe-types.html',
  styleUrl: './recipe-types.css'
})
export class RecipeTypes implements OnInit {

  private readonly service = inject(RecipeTypesService);

  readonly groups: RecipeTypeGroup[] = [
    {
      label: 'Tipovi obroka',
      category: 'MEAL'
    },
    {
      label: 'Tipovi jela',
      category: 'DISH'
    },
    {
      label: 'Tipovi ishrane',
      category: 'DIET'
    }
  ];

  readonly types = signal<RecipeType[]>([]);

  readonly loading = signal(false);
  readonly saving = signal(false);

  readonly error = signal('');
  readonly success = signal('');

  selectedGroup = this.groups[0];

  name = '';
  editingType: RecipeType | null = null;

  search = '';
  ascending = true;

  page = 1;
  readonly pageSize = 5;

  ngOnInit(): void {
    this.loadTypes();
  }

  loadTypes(): void {
    this.loading.set(true);
    this.error.set('');

    this.service.getAll().subscribe({
      next: (data) => {
        this.types.set(data);
        this.page = 1;
        this.loading.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.loading.set(false);
        this.handleError(err, 'load');
      }
    });
  }

  selectGroup(group: RecipeTypeGroup): void {
    this.selectedGroup = group;

    this.search = '';
    this.page = 1;
    this.ascending = true;

    this.resetForm();
    this.success.set('');
  }

  get filteredTypes(): RecipeType[] {
    const query = this.search
      .trim()
      .toLocaleLowerCase('sr-Latn');

    return this.types()
      .filter(type =>
        type.category === this.selectedGroup.category
      )
      .filter(type =>
        type.name
          .toLocaleLowerCase('sr-Latn')
          .includes(query)
      )
      .sort((first, second) => {
        const order = first.name.localeCompare(
          second.name,
          'sr-Latn'
        );

        return this.ascending ? order : -order;
      });
  }

  get visibleTypes(): RecipeType[] {
    const start = (this.page - 1) * this.pageSize;

    return this.filteredTypes.slice(
      start,
      start + this.pageSize
    );
  }

  get pageCount(): number {
    return Math.max(
      1,
      Math.ceil(this.filteredTypes.length / this.pageSize)
    );
  }

  changeSearch(value: string): void {
    this.search = value;
    this.page = 1;
  }

  changeSort(): void {
    this.ascending = !this.ascending;
    this.page = 1;
  }

  editType(type: RecipeType): void {
    this.editingType = type;
    this.name = type.name;

    this.error.set('');
    this.success.set('');
  }

  saveType(): void {
    if (this.saving() || this.loading()) {
      return;
    }

    this.error.set('');
    this.success.set('');

    const name = this.name.trim();

    if (!name) {
      this.error.set('Unesite naziv tipa.');
      return;
    }

    if (name.length > 255) {
      this.error.set(
        'Naziv tipa može imati najviše 255 karaktera.'
      );
      return;
    }

    const duplicate = this.types().some(type =>
      type.category === this.selectedGroup.category &&
      type.id !== this.editingType?.id &&
      type.name.toLocaleLowerCase('sr-Latn') ===
      name.toLocaleLowerCase('sr-Latn')
    );

    if (duplicate) {
      this.error.set(
        'Tip sa tim nazivom već postoji u ovoj grupi.'
      );
      return;
    }

    this.saving.set(true);

    const editing = this.editingType !== null;

    const request = this.editingType
      ? this.service.update(this.editingType.id, name)
      : this.service.create(
        name,
        this.selectedGroup.category
      );

    request.subscribe({
      next: (savedType) => {

        if (editing) {
          this.types.update(items =>
            items.map(item =>
              item.id === savedType.id ? savedType : item
            )
          );
        } else {
          this.types.update(items => [
            ...items,
            savedType
          ]);
        }

        this.search = '';

        const index = this.filteredTypes.findIndex(
          type => type.id === savedType.id
        );

        this.page = index >= 0
          ? Math.floor(index / this.pageSize) + 1
          : 1;

        this.resetForm();

        this.success.set(
          editing
            ? 'Tip recepta je uspešno izmenjen.'
            : 'Tip recepta je uspešno dodat.'
        );

        this.saving.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.saving.set(false);
        this.handleError(err, 'save');
      }
    });
  }

  deleteType(type: RecipeType): void {

    if (this.saving() || this.loading()) {
      return;
    }

    const confirmed = window.confirm(
      'Da li ste sigurni da želite da obrišete tip „'
      + type.name + '“?'
    );

    if (!confirmed) {
      return;
    }

    this.error.set('');
    this.success.set('');
    this.saving.set(true);

    this.service.delete(type.id).subscribe({
      next: () => {

        this.types.update(items =>
          items.filter(item => item.id !== type.id)
        );

        if (this.editingType?.id === type.id) {
          this.resetForm();
        }

        if (this.page > this.pageCount) {
          this.page = this.pageCount;
        }

        this.success.set(
          'Tip recepta je uspešno obrisan.'
        );

        this.saving.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.saving.set(false);
        this.handleError(err, 'delete');
      }
    });
  }

  resetForm(): void {
    this.name = '';
    this.editingType = null;
    this.error.set('');
  }

  private handleError(
    err: HttpErrorResponse,
    action: 'load' | 'save' | 'delete'
  ): void {

    this.success.set('');

    switch (err.status) {

      case 400:
        this.error.set('Proverite unesene podatke.');
        break;

      case 401:
        this.error.set(
          'Potrebno je da se ponovo prijavite.'
        );
        break;

      case 403:
        this.error.set(
          'Nemate administratorske privilegije.'
        );
        break;

      case 404:
        this.error.set(
          'Traženi tip recepta nije pronađen.'
        );
        break;

      case 409:
        if (action === 'delete') {
          this.error.set(
            'Ovaj tip se koristi u receptima i ne može se obrisati.'
          );
        } else {
          this.error.set(
            'Tip sa tim nazivom već postoji u ovoj grupi.'
          );
        }
        break;

      default:
        this.error.set(
          'Došlo je do greške prilikom komunikacije sa serverom.'
        );
    }
  }
}
