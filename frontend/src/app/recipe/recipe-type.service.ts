import { httpResource } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { environment } from '../../env/environment';
import { RecipeType } from './recipe-type.model';

@Injectable({ providedIn: 'root' })
export class RecipeTypeService {
    getRecipeTypes() {
        return httpResource<RecipeType[]>(() => `${environment.apiHost}/api/catalog/recipe-types`);
    }
}