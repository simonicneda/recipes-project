import { Component, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { User } from '../user.model';
import { UserProfileService } from '../user.profile.service';

@Component({
  selector: 'app-user-profile',
  standalone: true,
  imports: [RouterLink],
  styleUrl: './user-profile.css',
  templateUrl: './user-profile.html',
})
export class UserProfile implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly profileService = inject(UserProfileService);

  protected readonly user = signal<User | null>(null);
  protected readonly isOwnProfile = signal(true); // da li gledam svoj profil
  protected readonly notFound = signal(false); // da li korisnik ne postoji

  ngOnInit(): void {
    this.route.paramMap.subscribe(params => {
      const id = params.get('id');
      const myProfile = this.profileService.profile();

      // nema id-ja u adresi ILI je id isti kao moj -> prikaži moj profil
      if (!id || Number(id) === myProfile.id) {
        this.user.set(myProfile);
        this.isOwnProfile.set(true);
        this.notFound.set(false);
        return;
      }

      const found = this.profileService.getProfileById(Number(id));
      this.isOwnProfile.set(false);
      this.user.set(found ?? null);
      this.notFound.set(!found);
    });
  }
}