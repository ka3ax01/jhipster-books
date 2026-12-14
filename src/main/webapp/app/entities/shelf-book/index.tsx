import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import ShelfBook from './shelf-book';
import ShelfBookDeleteDialog from './shelf-book-delete-dialog';
import ShelfBookDetail from './shelf-book-detail';
import ShelfBookUpdate from './shelf-book-update';

const ShelfBookRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<ShelfBook />} />
    <Route path="new" element={<ShelfBookUpdate />} />
    <Route path=":id">
      <Route index element={<ShelfBookDetail />} />
      <Route path="edit" element={<ShelfBookUpdate />} />
      <Route path="delete" element={<ShelfBookDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default ShelfBookRoutes;
