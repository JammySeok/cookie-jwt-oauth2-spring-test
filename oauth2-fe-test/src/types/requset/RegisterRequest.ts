import { AccountRequest } from "./AccountRequest";
import { UserRequest } from "./UserRequest";

export interface RegisterRequest {
  account: AccountRequest;
  user: UserRequest;
}
