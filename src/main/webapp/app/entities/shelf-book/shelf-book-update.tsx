import React, { useEffect } from 'react';
import { Button, Col, FormText, Row } from 'react-bootstrap';
import { ValidatedField, ValidatedForm } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getEntities as getLibraryEntries } from 'app/entities/library-entry/library-entry.reducer';
import { getEntities as getShelves } from 'app/entities/shelf/shelf.reducer';

import { createEntity, getEntity, reset, updateEntity } from './shelf-book.reducer';

export const ShelfBookUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const shelves = useAppSelector(state => state.shelf.entities);
  const libraryEntries = useAppSelector(state => state.libraryEntry.entities);
  const shelfBookEntity = useAppSelector(state => state.shelfBook.entity);
  const loading = useAppSelector(state => state.shelfBook.loading);
  const updating = useAppSelector(state => state.shelfBook.updating);
  const updateSuccess = useAppSelector(state => state.shelfBook.updateSuccess);

  const handleClose = () => {
    navigate('/shelf-book');
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getShelves({}));
    dispatch(getLibraryEntries({}));
  }, []);

  useEffect(() => {
    if (updateSuccess) {
      handleClose();
    }
  }, [updateSuccess]);

  const saveEntity = values => {
    if (values.id !== undefined && typeof values.id !== 'number') {
      values.id = Number(values.id);
    }

    const entity = {
      ...shelfBookEntity,
      ...values,
      shelf: shelves.find(it => it.id.toString() === values.shelf?.toString()),
      libraryEntry: libraryEntries.find(it => it.id.toString() === values.libraryEntry?.toString()),
    };

    if (isNew) {
      dispatch(createEntity(entity));
    } else {
      dispatch(updateEntity(entity));
    }
  };

  const defaultValues = () =>
    isNew
      ? {}
      : {
          ...shelfBookEntity,
          shelf: shelfBookEntity?.shelf?.id,
          libraryEntry: shelfBookEntity?.libraryEntry?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="kutuphaneApp.shelfBook.home.createOrEditLabel" data-cy="ShelfBookCreateUpdateHeading">
            Create or edit a Shelf Book
          </h2>
        </Col>
      </Row>
      <Row className="justify-content-center">
        <Col md="8">
          {loading ? (
            <p>Loading...</p>
          ) : (
            <ValidatedForm mode="all" defaultValues={defaultValues()} onSubmit={saveEntity}>
              {!isNew && <ValidatedField name="id" required readOnly id="shelf-book-id" label="ID" validate={{ required: true }} />}
              <ValidatedField id="shelf-book-shelf" name="shelf" data-cy="shelf" label="Shelf" type="select" required>
                <option value="" key="0" />
                {shelves
                  ? shelves.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.name}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <FormText>This field is required.</FormText>
              <ValidatedField
                id="shelf-book-libraryEntry"
                name="libraryEntry"
                data-cy="libraryEntry"
                label="Library Entry"
                type="select"
                required
              >
                <option value="" key="0" />
                {libraryEntries
                  ? libraryEntries.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.id}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <FormText>This field is required.</FormText>
              <Button as={Link as any} id="cancel-save" data-cy="entityCreateCancelButton" to="/shelf-book" replace variant="info">
                <FontAwesomeIcon icon="arrow-left" />
                &nbsp;
                <span className="d-none d-md-inline">Back</span>
              </Button>
              &nbsp;
              <Button variant="primary" id="save-entity" data-cy="entityCreateSaveButton" type="submit" disabled={updating}>
                <FontAwesomeIcon icon="save" />
                &nbsp; Save
              </Button>
            </ValidatedForm>
          )}
        </Col>
      </Row>
    </div>
  );
};

export default ShelfBookUpdate;
