import { IUser } from 'app/shared/model/user.model';

export interface IShelf {
  id?: number;
  name?: string;
  user?: IUser;
}

export const defaultValue: Readonly<IShelf> = {};
