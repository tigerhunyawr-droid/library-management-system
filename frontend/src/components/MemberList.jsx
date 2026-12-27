import { useEffect, useState } from 'react';
import { api } from '../api/client.js';

export default function MemberList({ onError }) {
  const [members, setMembers] = useState([]);
  const [form, setForm] = useState({ name: '', email: '', phone: '' });

  const load = () => api.listMembers().then((data) => setMembers(data.content)).catch((e) => onError(e.message));
  useEffect(() => { load(); }, []);

  const submit = async (e) => {
    e.preventDefault();
    try {
      await api.createMember(form);
      setForm({ name: '', email: '', phone: '' });
      load();
    } catch (err) { onError(err.message); }
  };

  return (
    <section>
      <h2>Members</h2>
      <form onSubmit={submit} className="form">
        <input placeholder="Name" required value={form.name}
          onChange={(e) => setForm({ ...form, name: e.target.value })} />
        <input placeholder="Email" type="email" required value={form.email}
          onChange={(e) => setForm({ ...form, email: e.target.value })} />
        <input placeholder="Phone" value={form.phone}
          onChange={(e) => setForm({ ...form, phone: e.target.value })} />
        <button type="submit">Add member</button>
      </form>
      <table>
        <thead><tr><th>Name</th><th>Email</th><th>Phone</th><th>Status</th></tr></thead>
        <tbody>
          {members.map((member) => (
            <tr key={member.id}>
              <td>{member.name}</td><td>{member.email}</td><td>{member.phone || '-'}</td><td>{member.status}</td>
            </tr>
          ))}
        </tbody>
      </table>
      {members.length === 0 && <p>No members yet.</p>}
    </section>
  );
}
