import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import LibraryEntry from './library-entry';
import LibraryEntryDeleteDialog from './library-entry-delete-dialog';
import LibraryEntryDetail from './library-entry-detail';
import LibraryEntryUpdate from './library-entry-update';

const LibraryEntryRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<LibraryEntry />} />
    <Route path="new" element={<LibraryEntryUpdate />} />
    <Route path=":id">
      <Route index element={<LibraryEntryDetail />} />
      <Route path="edit" element={<LibraryEntryUpdate />} />
      <Route path="delete" element={<LibraryEntryDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default LibraryEntryRoutes;
