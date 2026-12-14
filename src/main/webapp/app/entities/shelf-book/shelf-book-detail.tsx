import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { Link, useParams } from 'react-router';
import {} from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './shelf-book.reducer';

export const ShelfBookDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const shelfBookEntity = useAppSelector(state => state.shelfBook.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="shelfBookDetailsHeading">Shelf Book</h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">ID</span>
          </dt>
          <dd>{shelfBookEntity.id}</dd>
          <dt>Shelf</dt>
          <dd>{shelfBookEntity.shelf ? shelfBookEntity.shelf.name : ''}</dd>
          <dt>Library Entry</dt>
          <dd>{shelfBookEntity.libraryEntry ? shelfBookEntity.libraryEntry.id : ''}</dd>
        </dl>
        <Button as={Link as any} to="/shelf-book" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" /> <span className="d-none d-md-inline">Back</span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/shelf-book/${shelfBookEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" /> <span className="d-none d-md-inline">Edit</span>
        </Button>
      </Col>
    </Row>
  );
};

export default ShelfBookDetail;
