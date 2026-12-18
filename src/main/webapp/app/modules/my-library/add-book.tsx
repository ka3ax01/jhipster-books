import React, { useState } from 'react';
import { Button } from 'react-bootstrap';
import { Link } from 'react-router';
import axios from 'axios';
import { IBook } from 'app/shared/model/book.model';
import { booksUrl, useMutation } from './api';
import ShelfPicker from './shelf-picker';

export default function AddBook({ book }: { book: IBook }) {
  const { pending, revision, run, refresh } = useMutation();
  const [picking, setPicking] = useState(false);
  if (!book.id) return null;
  return (
    <>
      {revision ? (
        <Link className="btn btn-outline-success btn-sm" to="/my/library">
          In library
        </Link>
      ) : (
        <Button size="sm" variant="outline-primary" disabled={pending} onClick={() => run(() => axios.put(booksUrl + '/' + book.id))}>
          {pending ? 'Adding…' : 'Add to library'}
        </Button>
      )}
      <Button size="sm" variant="outline-primary" disabled={pending} onClick={() => setPicking(true)}>
        Add to shelf
      </Button>
      {picking && <ShelfPicker book={book} close={() => setPicking(false)} refresh={refresh} />}
    </>
  );
}
