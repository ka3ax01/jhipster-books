import { ILibraryEntry } from 'app/shared/model/library-entry.model';
import { IUser } from 'app/shared/model/user.model';

export interface IShelf {
  id?: number;
  name?: string;
  user?: IUser;
  libraryEntries?: ILibraryEntry[] | null;
}

export const defaultValue: Readonly<IShelf> = {};
