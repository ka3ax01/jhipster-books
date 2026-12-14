import { ILibraryEntry } from 'app/shared/model/library-entry.model';
import { IShelf } from 'app/shared/model/shelf.model';

export interface IShelfBook {
  id?: number;
  shelf?: IShelf;
  libraryEntry?: ILibraryEntry;
}

export const defaultValue: Readonly<IShelfBook> = {};
