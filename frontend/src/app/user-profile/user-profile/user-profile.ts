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
  protected readonly isOwnProfile = signal(true);
  protected readonly notFound = signal(false);

  protected imageUrl(path: string): string {
    return this.profileService.imageUrl(path);
  }

  ngOnInit(): void {
    this.route.paramMap.subscribe(params => {
      const id = params.get('id');
      const requestedId = id ? Number(id) : this.profileService.myId;
      const isOwn = requestedId === this.profileService.myId;

      this.isOwnProfile.set(isOwn);
      this.notFound.set(false);

      const request$ = isOwn
        ? this.profileService.loadMyProfile()
        : this.profileService.getProfileById(requestedId);

      request$.subscribe({
        next: user => this.user.set(user),
        error: () => {
          this.user.set(null);
          this.notFound.set(true);
        },
      });
    });
  }
}