export interface User {
  id: number;
  username: string;
  profileImage: string;
  region: string;
  bio?: string | null;
  recipeCount: number;
}

export interface UpdateProfile {
  region: string;
  bio: string;
}