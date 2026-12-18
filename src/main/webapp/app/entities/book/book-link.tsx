import React from 'react';

export function parseBookUrl(value?: string | null) {
  if (!value || value.length > 2048 || !/^https?:\/\/[^/?#]+/i.test(value) || /[\s\\]/.test(value)) return null;
  try {
    const url = new URL(value);
    const authority = value.split(/[/?#]/)[2];
    if (!url.hostname || authority.includes('@') || authority.includes('%') || /[^a-z0-9.:[\]-]/i.test(authority)) return null;
    if (/%(?![0-9a-f]{2})/i.test(value)) return null;
    return url;
  } catch {
    return null;
  }
}

export default function BookLink({ url }: { url?: string | null }) {
  const link = parseBookUrl(url);
  if (!link) return url ? <span className="text-break">{url}</span> : null;
  return (
    <a className="text-break" href={link.href} title={link.href} target="_blank" rel="noopener noreferrer">
      {link.host} <span aria-hidden="true">↗</span>
      <span className="visually-hidden"> (opens in a new tab)</span>
    </a>
  );
}
