export interface UserProfile {
  id: string;
  firstName: string;
  lastName: string;
  email: string;
  roles: string[];
  createdAt?: string;
}

export interface UpdateProfileRequest {
  firstName: string;
  lastName: string;
}
