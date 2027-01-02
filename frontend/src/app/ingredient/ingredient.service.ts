import { Injectable, Signal } from '@angular/core';
import { httpResource } from '@angular/common/http';
import { Ingredient, IngredientType } from './ingredient.model';
import { environment } from '../../env/environment';
import { Allergen } from './allergen.model';

@Injectable({
  providedIn: 'root'
})
export class IngredientService {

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

  
}