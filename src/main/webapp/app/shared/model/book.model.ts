import dayjs from 'dayjs';

export interface IBook {
  id?: number;
  title?: string;
  author?: string;
  price?: number;
  description?: string | null;
  publishedDate?: dayjs.Dayjs | null;
  url?: string | null;
}

export const defaultValue: Readonly<IBook> = {};
