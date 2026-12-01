
import { Injectable } from '@angular/core';
import { User } from './user.model';

@Injectable({
    providedIn: 'root'
})
export class UserProfileService {

    private profile: User = {
        id: 1,
        username: 'korisnicko_ime',
        profileImage: 'https://i.pravatar.cc/150?img=5',
        region: 'Srbija',
        bio: 'Ovde ide biografija korisnika.',
        recipeCount: 10
    };
    private otherProfiles: User[] = [
        {
            id: 2,
            username: 'marko_kuvar',
            profileImage: 'https://i.pravatar.cc/150?img=12',
            region: 'Hrvatska',
            bio: 'Volim roštilj i testenine.',
            recipeCount: 4
        },
        {
            id: 3,
            username: 'ana_slastice',
            profileImage: 'https://i.pravatar.cc/150?img=32',
            region: 'Slovenija',
            recipeCount: 7
        }
    ];

    getProfile(): User {
        return this.profile;
    }

    getProfileById(id: number): User | undefined {
        return this.otherProfiles.find(u => u.id === id);
    }

    updateProfile(updatedData: Partial<User>): void {
        this.profile = {
            ...this.profile,
            ...updatedData
        };
    }
}
