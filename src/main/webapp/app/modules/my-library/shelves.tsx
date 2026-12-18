import React, { useState } from 'react';
import { Button, Form, ListGroup } from 'react-bootstrap';
import { Link } from 'react-router';
import axios from 'axios';
import { IShelf } from 'app/shared/model/shelf.model';
import { shelvesUrl, useMutation, usePage } from './api';
import Page from './page';

export default function Shelves() {
  const [page, setPage] = useState(1);
  const [name, setName] = useState('');
  const [editing, setEditing] = useState<IShelf>();
  const { pending, revision, refresh, run } = useMutation();
  const { items, ...pagination } = usePage<IShelf>(shelvesUrl, page, revision);
  const reset = () => {
    setName('');
    setEditing(undefined);
  };
  const submit = (event: React.FormEvent) => {
    event.preventDefault();
    const body = { name: name.trim() };
    if (!body.name || pending) return;
    if (editing) void run(() => axios.patch(shelvesUrl + '/' + editing.id, body), reset);
    else
      void run(
        () => axios.post(shelvesUrl, body),
        () => {
          reset();
          setPage(1);
        },
      );
  };
  return (
    <>
      <div className="d-flex align-items-center justify-content-between mb-3">
        <h2 className="mb-0">My shelves</h2>
        <Link to="/my/library">My library</Link>
      </div>
      <Form onSubmit={submit} className="d-flex gap-2 mb-4 flex-wrap">
        <Form.Control
          aria-label="Shelf name"
          className="w-auto flex-grow-1"
          maxLength={100}
          placeholder="Shelf name"
          value={name}
          onChange={e => setName(e.target.value)}
          disabled={pending}
          required
        />
        <Button type="submit" disabled={!name.trim() || pending}>
          {editing ? 'Save name' : 'Create shelf'}
        </Button>
        {editing && (
          <Button variant="outline-secondary" onClick={reset} disabled={pending}>
            Cancel
          </Button>
        )}
      </Form>
      <Page {...pagination} page={page} onPage={setPage} retry={refresh} empty="Create your first shelf, then add books from My library.">
        <ListGroup>
          {items.map(shelf => (
            <ListGroup.Item key={shelf.id} className="d-flex flex-wrap align-items-center gap-2">
              <Link className="me-auto text-break fw-semibold" to={'/my/shelves/' + shelf.id} state={{ name: shelf.name }}>
                {shelf.name}
              </Link>
              <span className="text-body-secondary me-2">Books: {shelf.libraryEntries?.length ?? 0}</span>
              <Button
                size="sm"
                variant="outline-primary"
                disabled={pending}
                onClick={() => {
                  setEditing(shelf);
                  setName(shelf.name ?? '');
                }}
              >
                Rename
              </Button>
              <Button
                size="sm"
                variant="outline-danger"
                disabled={pending}
                onClick={() => {
                  if (window.confirm('Delete “' + shelf.name + '”? Its books will stay in your library.')) {
                    void run(
                      () => axios.delete(shelvesUrl + '/' + shelf.id),
                      () => {
                        if (editing?.id === shelf.id) reset();
                      },
                    );
                  }
                }}
              >
                Delete
              </Button>
            </ListGroup.Item>
          ))}
        </ListGroup>
      </Page>
    </>
  );
}
