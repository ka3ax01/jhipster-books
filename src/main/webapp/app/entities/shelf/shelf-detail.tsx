import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { Link, useParams } from 'react-router';
import {} from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './shelf.reducer';

export const ShelfDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const shelfEntity = useAppSelector(state => state.shelf.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="shelfDetailsHeading">Shelf</h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">ID</span>
          </dt>
          <dd>{shelfEntity.id}</dd>
          <dt>
            <span id="name">Name</span>
          </dt>
          <dd>{shelfEntity.name}</dd>
          <dt>User</dt>
          <dd>{shelfEntity.user ? shelfEntity.user.login : ''}</dd>
          <dt>Library Entry</dt>
          <dd>
            {shelfEntity.libraryEntries
              ? shelfEntity.libraryEntries.map((val, i) => (
                  <span key={val.id}>
                    <a>{val.id}</a>
                    {shelfEntity.libraryEntries && i === shelfEntity.libraryEntries.length - 1 ? '' : ', '}
                  </span>
                ))
              : null}
          </dd>
        </dl>
        <Button as={Link as any} to="/shelf" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" /> <span className="d-none d-md-inline">Back</span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/shelf/${shelfEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" /> <span className="d-none d-md-inline">Edit</span>
        </Button>
      </Col>
    </Row>
  );
};

export default ShelfDetail;
