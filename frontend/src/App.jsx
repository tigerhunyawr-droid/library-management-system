import { useEffect, useState } from 'react';
import { api } from './api/client.js';
import Dashboard from './components/Dashboard.jsx';
import BookList from './components/BookList.jsx';
import MemberList from './components/MemberList.jsx';
import LoanList from './components/LoanList.jsx';

const TABS = ['Dashboard', 'Books', 'Members', 'Loans'];

export default function App() {
  const [tab, setTab] = useState('Dashboard');
  const [error, setError] = useState('');

  useEffect(() => {
    setError('');
  }, [tab]);

  return (
    <div className="app">
      <header>
        <h1>Library Admin Panel</h1>
        <p>Books, members, loans, due dates and fines — one place.</p>
      </header>
      <nav>
        {TABS.map((name) => (
          <button key={name} className={tab === name ? 'active' : ''} onClick={() => setTab(name)}>
            {name}
          </button>
        ))}
      </nav>
      {error && <div className="error">{error}</div>}
      <main>
        {tab === 'Dashboard' && <Dashboard onError={setError} />}
        {tab === 'Books' && <BookList onError={setError} />}
        {tab === 'Members' && <MemberList onError={setError} />}
        {tab === 'Loans' && <LoanList onError={setError} />}
      </main>
    </div>
  );
}
