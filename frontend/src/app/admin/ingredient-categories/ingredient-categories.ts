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
  IngredientCategory,
  IngredientCategoriesService
} from './ingredient-categories.service';

@Component({
  selector: 'app-ingredient-categories',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './ingredient-categories.html',
  styleUrl: './ingredient-categories.css'
})
export class IngredientCategories implements OnInit {

  private readonly service =
    inject(IngredientCategoriesService);

  readonly categories = signal<IngredientCategory[]>([]);

  readonly loading = signal(false);
  readonly saving = signal(false);

  readonly error = signal('');
  readonly success = signal('');

  name = '';

  editingCategory: IngredientCategory | null = null;

  search = '';
  ascending = true;

  page = 1;
  readonly pageSize = 5;

  ngOnInit(): void {
    this.loadCategories();
  }

  loadCategories(): void {
    this.loading.set(true);
    this.error.set('');

    this.service.getAll().subscribe({
      next: (data) => {
        this.categories.set(data);
        this.page = 1;
        this.loading.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.loading.set(false);
        this.handleError(err, 'load');
      }
    });
  }

  get filteredCategories(): IngredientCategory[] {
    const query = this.search
      .trim()
      .toLocaleLowerCase('sr-Latn');

    return this.categories()
      .filter(category =>
        category.name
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

  get visibleCategories(): IngredientCategory[] {
    const start = (this.page - 1) * this.pageSize;

    return this.filteredCategories.slice(
      start,
      start + this.pageSize
    );
  }

  get pageCount(): number {
    return Math.max(
      1,
      Math.ceil(
        this.filteredCategories.length / this.pageSize
      )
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

  editCategory(category: IngredientCategory): void {
    this.editingCategory = category;
    this.name = category.name;

    this.error.set('');
    this.success.set('');
  }

  saveCategory(): void {

    if (this.saving() || this.loading()) {
      return;
    }

    this.error.set('');
    this.success.set('');

    const name = this.name.trim();

    if (!name) {
      this.error.set('Unesite naziv kategorije.');
      return;
    }

    if (name.length > 255) {
      this.error.set(
        'Naziv kategorije može imati najviše 255 karaktera.'
      );
      return;
    }

    const duplicate = this.categories().some(category =>
      category.id !== this.editingCategory?.id &&
      category.name.toLocaleLowerCase('sr-Latn') ===
      name.toLocaleLowerCase('sr-Latn')
    );

    if (duplicate) {
      this.error.set(
        'Kategorija sa tim nazivom već postoji.'
      );
      return;
    }

    this.saving.set(true);

    const editing = this.editingCategory !== null;

    const request = this.editingCategory
      ? this.service.update(
        this.editingCategory.id,
        name
      )
      : this.service.create(name);

    request.subscribe({
      next: (savedCategory) => {

        if (editing) {

          this.categories.update(items =>
            items.map(item =>
              item.id === savedCategory.id
                ? savedCategory
                : item
            )
          );

        } else {

          this.categories.update(items => [
            ...items,
            savedCategory
          ]);

        }

        this.search = '';

        const index = this.filteredCategories.findIndex(
          category => category.id === savedCategory.id
        );

        this.page = index >= 0
          ? Math.floor(index / this.pageSize) + 1
          : 1;

        this.resetForm();

        this.success.set(
          editing
            ? 'Kategorija je uspešno izmenjena.'
            : 'Kategorija je uspešno dodata.'
        );

        this.saving.set(false);
      },

      error: (err: HttpErrorResponse) => {
        this.saving.set(false);
        this.handleError(err, 'save');
      }
    });
  }

  deleteCategory(category: IngredientCategory): void {

    if (this.saving() || this.loading()) {
      return;
    }

    const confirmed = window.confirm(
      'Da li ste sigurni da želite da obrišete kategoriju „'
      + category.name + '“?'
    );

    if (!confirmed) {
      return;
    }

    this.error.set('');
    this.success.set('');
    this.saving.set(true);

    this.service.delete(category.id).subscribe({

      next: () => {

        this.categories.update(items =>
          items.filter(item => item.id !== category.id)
        );

        if (this.editingCategory?.id === category.id) {
          this.resetForm();
        }

        if (this.page > this.pageCount) {
          this.page = this.pageCount;
        }

        this.success.set(
          'Kategorija je uspešno obrisana.'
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
    this.editingCategory = null;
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
          'Tražena kategorija nije pronađena.'
        );
        break;

      case 409:
        if (action === 'delete') {

          this.error.set(
            'Kategorija se koristi kod namirnica i ne može se obrisati.'
          );

        } else {

          this.error.set(
            'Kategorija sa tim nazivom već postoji.'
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
