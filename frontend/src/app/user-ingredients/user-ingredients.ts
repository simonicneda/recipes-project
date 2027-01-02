import { CommonModule } from '@angular/common';
import { Component, OnInit,inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { UserIngredientService } from '../ingredient/user-ingredient.service';
import { IngredientService } from '../ingredient/ingredient.service';
import { AuthService } from '../auth/auth.service';
import { AddUserIngredient, UserIngredient } from '../ingredient/user-ingredient';

interface Ingredient{
  id:number;
  name:string;
}

@Component({
  imports: [CommonModule,FormsModule],
  standalone:true,
  selector: 'app-user-ingredients',
  styleUrl: './user-ingredients.css',
  templateUrl: './user-ingredients.html',
})
export class UserIngredients implements OnInit{
  private userIngredientService=inject(UserIngredientService);
  private ingredientService=inject(IngredientService);
  private authService = inject(AuthService);

  userIngredients = signal<UserIngredient[]>([]);
  searchText=signal('');
  ingredientsResource=this.ingredientService.searchIngredients(this.searchText);

  selectedIngredient = signal<Ingredient | null>(null);
  brand = '';
  quantity: number | null = null;
  unit = '';
  expirationDate = '';
  userId!: number;

  isLoading = signal(false);
  isSaving = signal(false);
  errorMessage = signal('');

  units = [
    { value: 'GRAM', label: 'Gram (g)' },
    { value: 'KILOGRAM', label: 'Kilogram (kg)' },
    { value: 'MILLIGRAM', label: 'Miligram (mg)' },
    { value: 'MILLILITER', label: 'Mililitar (ml)' },
    { value: 'LITER', label: 'Litar (l)' },
    { value: 'PIECE', label: 'Komad' },
    { value: 'TEASPOON', label: 'Kašičica' },
    { value: 'TABLESPOON', label: 'Kašika' }
  ];


  ngOnInit(): void {
    const session=this.authService.session();
    if (!session) {
      this.errorMessage.set('Korisnik nije prijavljen.');
      return;
    }
    this.userId=session.id;

    this.loadUserIngredients();
  }

  loadUserIngredients(): void {
    this.isLoading.set(true);

    this.userIngredientService.getUserIngredients(this.userId).subscribe({
      next:(ingredients)=>{
        this.userIngredients.set(ingredients);
        this.isLoading.set(false);
      },
      error:(error)=>{
        if (error.status === 404) {
          this.userIngredients.set([]);
          this.errorMessage.set('');
        } else {
          this.errorMessage.set('Greska pri ucitavanju namirnica.');
        }

        this.isLoading.set(false);
      }
    });
  }

  onSearchChange(value: string): void {
    this.searchText.set(value);
    this.selectedIngredient.set(null);
  }

  selectIngredient(ingredient: Ingredient): void {
    this.selectedIngredient.set(ingredient);
    this.searchText.set(ingredient.name);
  }

  addIngredient(): void {
    if (!this.selectedIngredient()) {
      this.errorMessage.set('Izaberi namirnicu iz ponuđene liste.');
      return;
    }

    const dto: AddUserIngredient = {
      userId: this.userId,
      ingredientId: this.selectedIngredient()!.id,
      name: this.selectedIngredient()!.name,
      brand: this.brand.trim() || null,
      quantity: this.quantity,
      unit: this.unit || null,
      expirationDate: this.expirationDate || null
    };

    this.isSaving.set(true);
    this.errorMessage.set('');

    this.userIngredientService.addUserIngredient(dto).subscribe({
      next:()=>{
        this.resetForm();
        this.loadUserIngredients();
        this.isSaving.set(false);
      },
      error: (error) => {
        this.errorMessage.set(error.error || 'Greska pri dodavanju namirnice.');
        this.isSaving.set(false);
      }
    });
  }

  resetForm(): void {
    this.selectedIngredient.set(null);
    this.searchText.set('');
    this.brand = '';
    this.quantity = null;
    this.unit = '';
    this.expirationDate = '';
  }

  deleteIngredient(ingredient: UserIngredient): void {
    if (!confirm('Da li sigurno želiš da obrišeš namirnicu?')) {
      return;
    }

    this.userIngredientService.deleteUserIngredient(this.userId,ingredient.id).subscribe({
      next:()=>{
        this.userIngredients.update(items=>items.filter(item => item.id !== ingredient.id));
      },
      error: () => {
        this.errorMessage.set('Greska pri brisanju namirnice.');
      }
    });
  }
}
