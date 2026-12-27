import { useEffect, useState } from 'react';
import { api } from '../api/client.js';

export default function LoanList({ onError }) {
  const [loans, setLoans] = useState([]);
  const [filter, setFilter] = useState('');
  const [form, setForm] = useState({ bookId: '', memberId: '' });

  const load = (status = '') => api.listLoans(status).then((data) => setLoans(data.content)).catch((e) => onError(e.message));
  useEffect(() => { load(); }, []);

  const issue = async (e) => {
    e.preventDefault();
    try {
      await api.issueLoan(Number(form.bookId), Number(form.memberId));
      setForm({ bookId: '', memberId: '' });
      load(filter);
    } catch (err) { onError(err.message); }
  };

  return (
    <section>
      <h2>Loans</h2>
      <form onSubmit={issue} className="form">
        <input placeholder="Book ID" type="number" required value={form.bookId}
          onChange={(e) => setForm({ ...form, bookId: e.target.value })} />
        <input placeholder="Member ID" type="number" required value={form.memberId}
          onChange={(e) => setForm({ ...form, memberId: e.target.value })} />
        <button type="submit">Issue book</button>
      </form>
      <select value={filter} onChange={(e) => { setFilter(e.target.value); load(e.target.value); }}>
        <option value="">All loans</option>
        <option value="ACTIVE">Active</option>
        <option value="RETURNED">Returned</option>
      </select>
      <table>
        <thead><tr><th>Book</th><th>Member</th><th>Issued</th><th>Due</th><th>Fine</th><th>Status</th><th></th></tr></thead>
        <tbody>
          {loans.map((loan) => (
            <tr key={loan.id} className={loan.overdue ? 'overdue' : ''}>
              <td>{loan.bookTitle}</td><td>{loan.memberName}</td><td>{loan.issueDate}</td>
              <td>{loan.dueDate}</td><td>{loan.fineAmount}</td><td>{loan.status}</td>
              <td>{loan.status === 'ACTIVE' && (
                <button onClick={() => api.returnLoan(loan.id).then(() => load(filter)).catch((e) => onError(e.message))}>
                  Return
                </button>)}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      {loans.length === 0 && <p>No loans yet.</p>}
    </section>
  );
}
