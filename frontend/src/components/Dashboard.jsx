import { useEffect, useState } from 'react';
import { api } from '../api/client.js';

export default function Dashboard({ onError }) {
  const [stats, setStats] = useState(null);
  const [reminders, setReminders] = useState([]);

  useEffect(() => {
    api.stats().then(setStats).catch((e) => onError(e.message));
    api.reminders().then((data) => setReminders(data.reminders || [])).catch((e) => onError(e.message));
  }, [onError]);

  if (!stats) return <p>Loading dashboard...</p>;
  const cards = [
    ['Total books', stats.totalBooks],
    ['Total copies', stats.totalCopies],
    ['Available copies', stats.availableCopies],
    ['Members', stats.totalMembers],
    ['Active loans', stats.activeLoans],
    ['Overdue loans', stats.overdueLoans],
    ['Fines collected', stats.totalFinesCollected]
  ];
  return (
    <section>
      <div className="cards">
        {cards.map(([label, value]) => (
          <div className="card" key={label}>
            <span className="card-value">{value}</span>
            <span className="card-label">{label}</span>
          </div>
        ))}
      </div>
      <h2>Due-date reminders</h2>
      {reminders.length === 0 ? (
        <p>No books due soon and nothing overdue.</p>
      ) : (
        <ul>
          {reminders.map((line, i) => (
            <li key={i}>{line}</li>
          ))}
        </ul>
      )}
    </section>
  );
}
