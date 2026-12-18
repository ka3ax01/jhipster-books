import React, { useState } from 'react';
import { Button, Form, ListGroup } from 'react-bootstrap';
import { Link, useLocation, useParams } from 'react-router';
import axios from 'axios';
import { ILibraryEntry } from 'app/shared/model/library-entry.model';
import ShelfPicker from './shelf-picker';
import BookLink from 'app/entities/book/book-link';
import { ReadingStatus } from 'app/shared/model/enumerations/reading-status.model';
import { booksUrl, shelvesUrl, useMutation, usePage } from './api';
import Page from './page';

const labels: Record<ReadingStatus, string> = {
  UNSET: 'Not started',
  READING: 'Reading',
  READ: 'Read',
  ABANDONED: 'Abandoned',
};
const statuses = Object.values(ReadingStatus);

export default function Library() {
  const { shelfId } = useParams();
  const location = useLocation();
  const [page, setPage] = useState(1);
  const [status, setStatus] = useState('');
  const [favorites, setFavorites] = useState(false);
  const [selected, setSelected] = useState<ILibraryEntry>();
  const { revision, pending, run, refresh } = useMutation();
  const params = new URLSearchParams();
  if (status) params.set('status', status);
  if (favorites) params.set('favorite', 'true');
  const url = shelfId ? shelvesUrl + '/' + shelfId + '/books' : booksUrl + (params.size ? '?' + params.toString() : '');
  const { items, ...pagination } = usePage<ILibraryEntry>(url, page, revision);

  return (
    <>
      <div className="d-flex flex-wrap align-items-center gap-3 mb-3">
        <h2 className="mb-0 me-auto text-break">{shelfId ? location.state?.name || 'Shelf books' : 'My library'}</h2>
        <Link to="/my/shelves">My shelves</Link>
        {shelfId ? (
          <Link to="/my/library">My library</Link>
        ) : (
          <Link className="btn btn-primary" to="/book">
            Browse catalog
          </Link>
        )}
      </div>
      {!shelfId && (
        <div className="d-flex gap-3 align-items-center mb-3 flex-wrap">
          <Form.Select
            className="w-auto"
            aria-label="Filter by status"
            value={status}
            onChange={e => {
              setStatus(e.target.value);
              setPage(1);
            }}
          >
            <option value="">All statuses</option>
            {statuses.map(value => (
              <option value={value} key={value}>
                {labels[value]}
              </option>
            ))}
          </Form.Select>
          <Form.Check
            id="favorites-only"
            label="Favorites only"
            checked={favorites}
            onChange={e => {
              setFavorites(e.target.checked);
              setPage(1);
            }}
          />
        </div>
      )}
      <Page
        {...pagination}
        page={page}
        onPage={setPage}
        retry={refresh}
        empty={
          shelfId ? (
            <>
              This shelf is empty. Choose books from <Link to="/my/library">My library</Link>.
            </>
          ) : status || favorites ? (
            'No books match these filters.'
          ) : (
            'Add a book from the catalog to start your library.'
          )
        }
      >
        <ListGroup>
          {items.map(entry => {
            const book = entry.book;
            if (!book?.id) return <ListGroup.Item key={entry.id}>Book unavailable</ListGroup.Item>;
            const path = booksUrl + '/' + book.id;
            const remove = () => {
              const question = shelfId ? 'Remove this book from the shelf?' : 'Remove this book from your library and all shelves?';
              if (window.confirm(question)) void run(() => axios.delete(shelfId ? url + '/' + book.id : path));
            };
            return (
              <ListGroup.Item key={entry.id} className="d-flex flex-wrap gap-2 align-items-center py-3">
                <div className="me-auto text-break">
                  <Link className="fw-semibold" to={'/book/' + book.id}>
                    {book.title}
                  </Link>
                  {book.url && (
                    <div className="small">
                      <BookLink url={book.url} />
                    </div>
                  )}
                  <div className="small text-body-secondary">{entry.shelves?.map(s => s.name).join(' · ')}</div>
                </div>
                <Form.Select
                  size="sm"
                  className="w-auto"
                  aria-label={'Status of ' + book.title}
                  value={entry.status}
                  disabled={pending}
                  onChange={e => {
                    const value = e.target.value;
                    void run(() => axios.patch(path + '/status', { status: value }));
                  }}
                >
                  {statuses.map(value => (
                    <option key={value} value={value}>
                      {labels[value]}
                    </option>
                  ))}
                </Form.Select>
                <Button
                  size="sm"
                  variant={entry.favorite ? 'warning' : 'outline-secondary'}
                  aria-pressed={entry.favorite}
                  disabled={pending}
                  onClick={() => run(() => axios.patch(path + '/favorite', { favorite: !entry.favorite }))}
                >
                  {entry.favorite ? '★ Favorite' : '☆ Favorite'}
                </Button>
                {!shelfId && (
                  <Button size="sm" variant="outline-primary" disabled={pending} onClick={() => setSelected(entry)}>
                    Shelves
                  </Button>
                )}
                <Button size="sm" variant="outline-danger" disabled={pending} onClick={remove}>
                  {shelfId ? 'Remove from shelf' : 'Remove'}
                </Button>
              </ListGroup.Item>
            );
          })}
        </ListGroup>
      </Page>
      {selected?.book && <ShelfPicker book={selected.book} close={() => setSelected(undefined)} refresh={refresh} />}
    </>
  );
}
