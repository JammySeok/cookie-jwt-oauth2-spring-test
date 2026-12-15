export type Gender = "MALE" | "FEMALE" | "NONE";

export interface UserRequest {
  name: string | null;
  birth: string | null;
  phone: string | null;
  gender: Gender;
}
