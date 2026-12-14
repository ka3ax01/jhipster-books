import React, { useEffect } from 'react';
import { Button, Col, FormText, Row } from 'react-bootstrap';
import { ValidatedField, ValidatedForm } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getEntities as getBooks } from 'app/entities/book/book.reducer';
import { getUsers } from 'app/modules/administration/user-management/user-management.reducer';
import { ReadingStatus } from 'app/shared/model/enumerations/reading-status.model';

import { createEntity, getEntity, reset, updateEntity } from './library-entry.reducer';

export const LibraryEntryUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const users = useAppSelector(state => state.userManagement.users);
  const books = useAppSelector(state => state.book.entities);
  const libraryEntryEntity = useAppSelector(state => state.libraryEntry.entity);
  const loading = useAppSelector(state => state.libraryEntry.loading);
  const updating = useAppSelector(state => state.libraryEntry.updating);
  const updateSuccess = useAppSelector(state => state.libraryEntry.updateSuccess);
  const readingStatusValues = Object.keys(ReadingStatus);

  const handleClose = () => {
    navigate('/library-entry');
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getUsers({}));
    dispatch(getBooks({}));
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
      ...libraryEntryEntity,
      ...values,
      user: users.find(it => it.id.toString() === values.user?.toString()),
      book: books.find(it => it.id.toString() === values.book?.toString()),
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
          status: 'UNSET',
          ...libraryEntryEntity,
          user: libraryEntryEntity?.user?.id,
          book: libraryEntryEntity?.book?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="kutuphaneApp.libraryEntry.home.createOrEditLabel" data-cy="LibraryEntryCreateUpdateHeading">
            Create or edit a Library Entry
          </h2>
        </Col>
      </Row>
      <Row className="justify-content-center">
        <Col md="8">
          {loading ? (
            <p>Loading...</p>
          ) : (
            <ValidatedForm mode="all" defaultValues={defaultValues()} onSubmit={saveEntity}>
              {!isNew && <ValidatedField name="id" required readOnly id="library-entry-id" label="ID" validate={{ required: true }} />}
              <ValidatedField label="Status" id="library-entry-status" name="status" data-cy="status" type="select">
                {readingStatusValues.map(readingStatus => (
                  <option value={readingStatus} key={readingStatus}>
                    {readingStatus}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField label="Favorite" id="library-entry-favorite" name="favorite" data-cy="favorite" check type="checkbox" />
              <ValidatedField id="library-entry-user" name="user" data-cy="user" label="User" type="select" required>
                <option value="" key="0" />
                {users
                  ? users.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.login}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <FormText>This field is required.</FormText>
              <ValidatedField id="library-entry-book" name="book" data-cy="book" label="Book" type="select" required>
                <option value="" key="0" />
                {books
                  ? books.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.title}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <FormText>This field is required.</FormText>
              <Button as={Link as any} id="cancel-save" data-cy="entityCreateCancelButton" to="/library-entry" replace variant="info">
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

export default LibraryEntryUpdate;
