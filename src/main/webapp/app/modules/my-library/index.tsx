import React from 'react';
import { Route } from 'react-router';
import { useAppSelector } from 'app/config/store';
import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';
import PageNotFound from 'app/shared/error/page-not-found';
import Library from './library';
import Shelves from './shelves';

export default function PersonalLibrary() {
  const login = useAppSelector(state => state.authentication.account.login);
  return (
    <ErrorBoundaryRoutes key={login}>
      <Route path="library" element={<Library key="library" />} />
      <Route path="shelves" element={<Shelves />} />
      <Route path="shelves/:shelfId" element={<Library />} />
      <Route path="*" element={<PageNotFound />} />
    </ErrorBoundaryRoutes>
  );
}
