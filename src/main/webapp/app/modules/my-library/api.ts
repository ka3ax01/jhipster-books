import { useEffect, useState } from 'react';
import axios from 'axios';
import { toast } from 'react-toastify';

export const booksUrl = 'api/my/library/books';
export const shelvesUrl = 'api/my/shelves';

export function usePage<T>(url: string, page: number, revision: number) {
  const [items, setItems] = useState<T[]>([]);
  const [total, setTotal] = useState(0);
  const [loading, setLoading] = useState(true);
  const [failed, setFailed] = useState(false);

  useEffect(() => {
    const controller = new AbortController();
    const { signal } = controller;
    setLoading(true);
    setFailed(false);
    axios
      .get<T[]>(url, { params: { page: page - 1, size: 20 }, signal })
      .then(({ data, headers }) => {
        if (signal.aborted) return;
        setItems(data);
        setTotal(Number(headers['x-total-count'] ?? data.length));
      })
      .catch(() => {
        if (!signal.aborted) setFailed(true);
      })
      .finally(() => {
        if (!signal.aborted) setLoading(false);
      });
    return () => controller.abort();
  }, [url, page, revision]);

  return { items, total, loading, failed };
}

export function useMutation() {
  const [pending, setPending] = useState(false);
  const [revision, setRevision] = useState(0);
  const refresh = () => setRevision(n => n + 1);
  const run = async (action: () => Promise<unknown>, onSuccess?: () => void) => {
    setPending(true);
    try {
      await action();
      onSuccess?.();
      refresh();
    } catch {
      toast.error('Could not save changes. Please try again.');
    } finally {
      setPending(false);
    }
  };
  return { pending, revision, refresh, run };
}
