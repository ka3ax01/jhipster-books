import React from 'react';
import { Route } from 'react-router'; // eslint-disable-line

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';
import PageNotFound from 'app/shared/error/page-not-found';

import Book from './book';
import LibraryEntry from './library-entry';
import Shelf from './shelf';
import ShelfBook from './shelf-book';
/* jhipster-needle-add-route-import - JHipster will add routes here */

export default () => {
  return (
    <div>
      <ErrorBoundaryRoutes>
        {/* prettier-ignore */}
        <Route path="/book/*" element={<Book />} />
        <Route path="/library-entry/*" element={<LibraryEntry />} />
        <Route path="/shelf/*" element={<Shelf />} />
        <Route path="/shelf-book/*" element={<ShelfBook />} />
        {/* jhipster-needle-add-route-path - JHipster will add routes here */}
        <Route path="*" element={<PageNotFound />} />
      </ErrorBoundaryRoutes>
    </div>
  );
};
