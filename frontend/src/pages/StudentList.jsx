import { useEffect, useMemo, useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { deleteStudent, getStudents } from '../api.js';

export default function StudentList() {
  const location = useLocation();
  const navigate = useNavigate();

  const [students, setStudents] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [search, setSearch] = useState('');
  const [flash, setFlash] = useState(location.state?.message ?? '');

  // The add/edit form passes a success message through router state; show it once.
  useEffect(() => {
    if (location.state?.message) {
      navigate(location.pathname, { replace: true, state: null });
    }
  }, []); // eslint-disable-line react-hooks/exhaustive-deps

  async function load() {
    setLoading(true);
    setError('');
    try {
      setStudents(await getStudents());
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    load();
  }, []);

  async function handleDelete(student) {
    if (!window.confirm(`Delete ${student.name}? This cannot be undone.`)) return;
    try {
      await deleteStudent(student.id);
      setStudents((current) => current.filter((s) => s.id !== student.id));
      setFlash(`${student.name} was deleted.`);
    } catch (err) {
      setError(err.message);
    }
  }

  const visible = useMemo(() => {
    const q = search.trim().toLowerCase();
    if (!q) return students;
    return students.filter((s) =>
      [s.name, s.email, s.course].some((field) => field.toLowerCase().includes(q)),
    );
  }, [students, search]);

  return (
    <section>
      <div className="page-head">
        <h1>Students</h1>
        <Link className="btn btn-primary" to="/students/new">
          + Add student
        </Link>
      </div>

      {flash && (
        <div className="alert alert-success" role="status">
          {flash}
          <button className="alert-close" onClick={() => setFlash('')} aria-label="Dismiss">
            ×
          </button>
        </div>
      )}

      {error && (
        <div className="alert alert-error" role="alert">
          {error}
          <button className="btn btn-small" onClick={load}>
            Retry
          </button>
        </div>
      )}

      {loading ? (
        <p className="muted">Loading students…</p>
      ) : (
        !error && (
          <>
            <input
              className="search"
              type="search"
              placeholder="Search by name, email or course"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              aria-label="Search students"
            />

            {students.length === 0 ? (
              <p className="empty">
                No students yet. <Link to="/students/new">Add the first one.</Link>
              </p>
            ) : visible.length === 0 ? (
              <p className="empty">No students match “{search}”.</p>
            ) : (
              <div className="table-wrap">
                <table>
                  <thead>
                    <tr>
                      <th>ID</th>
                      <th>Name</th>
                      <th>Email</th>
                      <th>Age</th>
                      <th>Course</th>
                      <th className="actions-col">Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    {visible.map((s) => (
                      <tr key={s.id}>
                        <td>{s.id}</td>
                        <td>{s.name}</td>
                        <td>{s.email}</td>
                        <td>{s.age}</td>
                        <td>{s.course}</td>
                        <td className="actions-col">
                          <Link className="btn btn-small" to={`/students/${s.id}/edit`}>
                            Edit
                          </Link>
                          <button className="btn btn-small btn-danger" onClick={() => handleDelete(s)}>
                            Delete
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
            <p className="muted count">
              Showing {visible.length} of {students.length}
            </p>
          </>
        )
      )}
    </section>
  );
}
