import { IBook } from 'app/shared/model/book.model';
import { ReadingStatus } from 'app/shared/model/enumerations/reading-status.model';
import { IShelf } from 'app/shared/model/shelf.model';
import { IUser } from 'app/shared/model/user.model';

export interface ILibraryEntry {
  id?: number;
  status?: keyof typeof ReadingStatus;
  favorite?: boolean;
  user?: IUser;
  book?: IBook;
  shelves?: IShelf[] | null;
}

export const defaultValue: Readonly<ILibraryEntry> = {
  favorite: false,
};
