import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { TextFormat } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useLibraryAccess } from 'app/modules/my-library/access';
import BookLink from './book-link';
import AddBook from 'app/modules/my-library/add-book';
import { APP_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './book.reducer';

export const BookDetail = () => {
  const dispatch = useAppDispatch();
  const { isAdmin, canUseLibrary } = useLibraryAccess();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const bookEntity = useAppSelector(state => state.book.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="bookDetailsHeading">Book</h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">ID</span>
          </dt>
          <dd>{bookEntity.id}</dd>
          <dt>
            <span id="title">Title</span>
          </dt>
          <dd>{bookEntity.title}</dd>
          <dt>
            <span id="author">Author</span>
          </dt>
          <dd>{bookEntity.author}</dd>
          <dt>
            <span id="price">Price</span>
          </dt>
          <dd>{bookEntity.price}</dd>
          <dt>
            <span id="description">Description</span>
          </dt>
          <dd>{bookEntity.description}</dd>
          <dt>
            <span id="publishedDate">Published Date</span>
          </dt>
          <dd>{bookEntity.publishedDate ? <TextFormat value={bookEntity.publishedDate} type="date" format={APP_DATE_FORMAT} /> : null}</dd>
          <dt>
            <span id="url">Url</span>
          </dt>
          <dd>
            <BookLink url={bookEntity.url} />
          </dd>
        </dl>
        <Button as={Link as any} to="/book" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" /> <span className="d-none d-md-inline">Back</span>
        </Button>
        &nbsp;
        {canUseLibrary && bookEntity.id === Number(id) && <AddBook book={bookEntity} />}
        {isAdmin && (
          <Button as={Link as any} to={`/book/${bookEntity.id}/edit`} replace variant="primary">
            <FontAwesomeIcon icon="pencil-alt" /> <span className="d-none d-md-inline">Edit</span>
          </Button>
        )}
      </Col>
    </Row>
  );
};

export default BookDetail;
