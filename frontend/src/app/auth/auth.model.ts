export type Role = 'USER' | 'ADMIN';

//ono što saljemo beku ima polja kao LoginDTO
export interface Credentials {
    username: string;
    password: string;
}

//ono sto bek vraca posle uspesne prijave ima polja LoginResponseDTO 
export interface Session {
    token: string;
    refreshToken: string;
    id: number;
    username: string;
    role: Role;
}