import { useEffect, useState } from 'react';
import { api } from '../api/client.js';

export default function BookList({ onError }) {
  const [books, setBooks] = useState([]);
  const [query, setQuery] = useState('');
  const [form, setForm] = useState({ title: '', author: '', isbn: '', category: '', totalCopies: 1 });

  const load = (q = '') => api.listBooks(q).then((data) => setBooks(data.content)).catch((e) => onError(e.message));
  useEffect(() => { load(); }, []);

  const submit = async (e) => {
    e.preventDefault();
    try {
      await api.createBook({ ...form, totalCopies: Number(form.totalCopies) });
      setForm({ title: '', author: '', isbn: '', category: '', totalCopies: 1 });
      load(query);
    } catch (err) { onError(err.message); }
  };

  return (
    <section>
      <h2>Books</h2>
      <input placeholder="Search title, author, ISBN or category" value={query}
        onChange={(e) => { setQuery(e.target.value); load(e.target.value); }} />
      <form onSubmit={submit} className="form">
        <input placeholder="Title" required value={form.title}
          onChange={(e) => setForm({ ...form, title: e.target.value })} />
        <input placeholder="Author" required value={form.author}
          onChange={(e) => setForm({ ...form, author: e.target.value })} />
        <input placeholder="ISBN" value={form.isbn}
          onChange={(e) => setForm({ ...form, isbn: e.target.value })} />
        <input placeholder="Category" value={form.category}
          onChange={(e) => setForm({ ...form, category: e.target.value })} />
        <input type="number" min="1" placeholder="Copies" value={form.totalCopies}
          onChange={(e) => setForm({ ...form, totalCopies: e.target.value })} />
        <button type="submit">Add book</button>
      </form>
      <table>
        <thead><tr><th>Title</th><th>Author</th><th>Category</th><th>Copies</th><th>Available</th><th></th></tr></thead>
        <tbody>
          {books.map((book) => (
            <tr key={book.id}>
              <td>{book.title}</td><td>{book.author}</td><td>{book.category || '-'}</td>
              <td>{book.totalCopies}</td><td>{book.availableCopies}</td>
              <td><button onClick={() => api.deleteBook(book.id).then(() => load(query)).catch((e) => onError(e.message))}>Delete</button></td>
            </tr>
          ))}
        </tbody>
      </table>
      {books.length === 0 && <p>No books yet. Add the first one above.</p>}
    </section>
  );
}
