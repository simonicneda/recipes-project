import { Injectable, Signal } from '@angular/core';
import { httpResource } from '@angular/common/http';
import { UserIngredient } from './user-ingredient';
import { Ingredient, IngredientType } from './ingredient.model';
import { environment } from '../../env/environment';
import { Allergen } from './allergen.model';

@Injectable({
  providedIn: 'root'
})
export class IngredientService {

  private userIngredients: UserIngredient[] = [
    {
      id: 1,
      userId: 1,
      ingredient: {
        id: 1,
        name: 'Brašno',
        category: 'Žitarice',
        unit: 'g',
        type: IngredientType.GENERIC,
        allergenIds: [1]
      }
    },
    {
      id: 2,
      userId: 1,
      ingredient: {
        id: 2,
        name: 'Mleko',
        category: 'Mlečni proizvodi',
        unit: 'ml',
        type: IngredientType.GENERIC,
        allergenIds: [2]
      }
    },
    {
      id: 3,
      userId: 1,
      ingredient: {
        id: 3,
        name: 'Jaja',
        category: 'Mlečni proizvodi',
        unit: 'kom',
        type: IngredientType.GENERIC,
        allergenIds: [3]
      }
    }
  ];

  // pretraga namirnica iz baze, zahtev se šalje tek kad je nešto ukucano
  searchIngredients(name: Signal<string>) {
    return httpResource<Ingredient[]>(() => {
      const text = name().trim();
      return text
        ? { url: `${environment.apiHost}/api/catalog/ingredients`, params: { name: text } }
        : undefined;
    });
  }
  getAllergens() {
    return httpResource<Allergen[]>(() => `${environment.apiHost}/api/catalog/allergens`);
  }

  getUserIngredients(): UserIngredient[] {
    return this.userIngredients;
  }
}