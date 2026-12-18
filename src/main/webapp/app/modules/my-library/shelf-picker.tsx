import React, { useState } from 'react';
import { Button, Form, ListGroup, Modal } from 'react-bootstrap';
import { Link } from 'react-router';
import axios from 'axios';
import { IBook } from 'app/shared/model/book.model';
import { IShelf } from 'app/shared/model/shelf.model';
import { shelvesUrl, useMutation, usePage } from './api';
import Page from './page';
export default function ShelfPicker({ book, close, refresh }: { book: IBook; close: () => void; refresh: () => void }) {
  const [name, setName] = useState('');
  const [page, setPage] = useState(1);
  const { pending, revision, run, refresh: retry } = useMutation();
  const { items, ...pagination } = usePage<IShelf>(shelvesUrl, page, revision);

  if (!book?.id) return null;
  return (
    <Modal show onHide={close} centered>
      <Modal.Header closeButton>
        <Modal.Title>Choose shelves for {book.title}</Modal.Title>
      </Modal.Header>
      <Modal.Body>
        <p className="text-body-secondary">
          Selecting a shelf adds this book to your library. Removing it from a shelf keeps it in your library.
        </p>
        <Form
          className="d-flex gap-2 mb-3"
          onSubmit={event => {
            event.preventDefault();
            if (!name.trim() || pending) return;
            void run(
              () => axios.post(shelvesUrl, { name: name.trim() }),
              () => {
                setPage(1);
                setName('');
              },
            );
          }}
        >
          <Form.Control
            aria-label="New shelf name"
            placeholder="New shelf name"
            value={name}
            maxLength={100}
            disabled={pending}
            onChange={event => setName(event.target.value)}
          />
          <Button type="submit" disabled={pending || !name.trim()}>
            Create
          </Button>
        </Form>
        <Page {...pagination} page={page} onPage={setPage} retry={retry} empty="You have no shelves yet.">
          <ListGroup variant="flush">
            {items.map(shelf => {
              const included = shelf.libraryEntries?.some(item => item.book?.id === book.id);
              const url = shelvesUrl + '/' + shelf.id + '/books/' + book.id;
              return (
                <ListGroup.Item key={shelf.id}>
                  <Form.Check
                    id={'shelf-' + shelf.id}
                    label={shelf.name}
                    checked={!!included}
                    disabled={pending}
                    onChange={() => run(() => (included ? axios.delete(url) : axios.put(url)), refresh)}
                  />
                </ListGroup.Item>
              );
            })}
          </ListGroup>
        </Page>
      </Modal.Body>
      <Modal.Footer>
        <Link to="/my/shelves" className="me-auto">
          Manage shelves
        </Link>
        <Button onClick={close}>Done</Button>
      </Modal.Footer>
    </Modal>
  );
}
