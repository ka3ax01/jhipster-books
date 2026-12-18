import React, { useEffect } from 'react';
import { Button, Spinner } from 'react-bootstrap';
import { JhiPagination } from 'react-jhipster';

interface Props {
  page: number;
  total: number;
  loading: boolean;
  failed: boolean;
  onPage: (value: number) => void;
  retry: () => void;
  empty: React.ReactNode;
  children: React.ReactNode;
}

export default function Page({ page, total, loading, failed, onPage, retry, empty, children }: Props) {
  const last = Math.max(1, Math.ceil(total / 20));
  useEffect(() => {
    if (!loading && !failed && page > last) onPage(last);
  }, [page, last, loading, failed, onPage]);

  if (loading)
    return (
      <Spinner role="status">
        <span className="visually-hidden">Loading…</span>
      </Spinner>
    );
  if (failed)
    return (
      <div role="alert" className="alert alert-warning">
        Unable to load this page.{' '}
        <Button variant="link" onClick={retry}>
          Retry
        </Button>
      </div>
    );
  if (!total) return <div className="text-body-secondary py-3">{empty}</div>;
  return (
    <>
      {children}
      {total > 20 && (
        <div className="d-flex justify-content-center mt-3">
          <JhiPagination activePage={page} itemsPerPage={20} maxButtons={5} totalItems={total} onSelect={onPage} />
        </div>
      )}
    </>
  );
}
