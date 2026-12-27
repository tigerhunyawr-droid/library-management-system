// Minimal API client for the Library Management System backend.
// The dev API key is the same default as the backend (change it in production).
const API_KEY = import.meta.env.VITE_API_KEY || 'dev-secret-key-change-me';
const BASE = import.meta.env.VITE_API_BASE || '';

async function request(path, options = {}) {
  const response = await fetch(BASE + path, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      'X-API-Key': API_KEY,
      ...(options.headers || {})
    }
  });
  if (!response.ok) {
    const body = await response.json().catch(() => ({}));
    throw new Error(body.detail || `Request failed with ${response.status}`);
  }
  if (response.status === 204) return null;
  return response.json();
}

export const api = {
  stats: () => request('/api/v1/admin/stats'),
  reminders: () => request('/api/v1/admin/reminders'),
  listBooks: (q = '') => request(`/api/v1/books?size=50${q ? `&q=${encodeURIComponent(q)}` : ''}`),
  createBook: (book) => request('/api/v1/books', { method: 'POST', body: JSON.stringify(book) }),
  deleteBook: (id) => request(`/api/v1/books/${id}`, { method: 'DELETE' }),
  listMembers: () => request('/api/v1/members?size=50'),
  createMember: (member) => request('/api/v1/members', { method: 'POST', body: JSON.stringify(member) }),
  listLoans: (status = '') => request(`/api/v1/loans?size=50${status ? `&status=${status}` : ''}`),
  issueLoan: (bookId, memberId) =>
    request('/api/v1/loans/issue', { method: 'POST', body: JSON.stringify({ bookId, memberId }) }),
  returnLoan: (id) => request(`/api/v1/loans/${id}/return`, { method: 'POST' }),
  overdue: () => request('/api/v1/loans/overdue')
};
