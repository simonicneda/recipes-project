import { Service, signal } from '@angular/core';
import { User } from './user.model';

@Service()
export class UserProfileService {
    private readonly myProfile = signal<User>({
        id: 1,
        username: 'sara_kuvarica',
        profileImage: 'avatars/korisnik1.jpg',
        region: 'Srbija',
        bio: 'Ovde ide biografija korisnika.',
        recipeCount: 10
    });


    readonly profile = this.myProfile.asReadonly();

    private readonly otherProfiles: User[] = [
        {
            id: 2,
            username: 'marko_kuvar',
            profileImage: 'avatars/korisnik2.jpg',
            region: 'Hrvatska',
            bio: 'Volim roštilj i testenine.',
            recipeCount: 4
        },
        {
            id: 3,
            username: 'ana_palacinka',
            profileImage: 'avatars/korisnik3.jpg',
            region: 'Slovenija',
            recipeCount: 7
        }
    ];

    getProfileById(id: number): User | undefined {
        return this.otherProfiles.find(u => u.id === id);
    }

    updateProfile(updatedData: Partial<User>): void {
        this.myProfile.update(p => ({ ...p, ...updatedData }));
    }
}