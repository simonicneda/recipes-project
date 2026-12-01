import { Component, OnInit } from '@angular/core';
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
  user: User | null = null;
  isOwnProfile = true;   //da li gledam svoj profil
  notFound = false;   //da li korisnik ne postoji



  constructor(
    private route: ActivatedRoute,
    private profileService: UserProfileService
  ) { }

  ngOnInit(): void {
    this.route.paramMap.subscribe(params => {
      const id = params.get('id');
      const myProfile = this.profileService.getProfile();

      // nema id-ja u adresi ILI je id isti kao moj -> prikaži moj profil
      if (!id || Number(id) === myProfile.id) {
        this.user = myProfile;
        this.isOwnProfile = true;
        this.notFound = false;
        return;
      }

      const found = this.profileService.getProfileById(Number(id));
      this.isOwnProfile = false;
      this.user = found ?? null;
      this.notFound = !found;
    });
  }
}