import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { addStudent, getStudent, updateStudent } from '../api.js';
import { validateStudent } from '../validation.js';

const EMPTY = { name: '', email: '', age: '', course: '' };

/** Used for both "Add student" (/students/new) and "Edit student" (/students/:id/edit). */
export default function StudentForm() {
  const { id } = useParams();
  const isEdit = Boolean(id);
  const navigate = useNavigate();

  const [values, setValues] = useState(EMPTY);
  const [touched, setTouched] = useState({});
  const [serverErrors, setServerErrors] = useState({});
  const [formError, setFormError] = useState('');
  const [loading, setLoading] = useState(isEdit);
  const [saving, setSaving] = useState(false);

  // Edit mode: load the existing record.
  useEffect(() => {
    if (!isEdit) return;
    let cancelled = false;
    setLoading(true);
    getStudent(id)
      .then((s) => {
        if (!cancelled) {
          setValues({ name: s.name, email: s.email, age: String(s.age), course: s.course });
        }
      })
      .catch((err) => {
        if (!cancelled) setFormError(err.status === 404 ? 'That student no longer exists.' : err.message);
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });
    return () => {
      cancelled = true;
    };
  }, [id, isEdit]);

  const clientErrors = validateStudent(values);

  // Show a client error only after the field was visited (or submit was tried);
  // server errors (e.g. duplicate email) show immediately.
  const errorFor = (field) => serverErrors[field] || (touched[field] ? clientErrors[field] : '');

  function handleChange(e) {
    const { name, value } = e.target;
    setValues((v) => ({ ...v, [name]: value }));
    setServerErrors((prev) => {
      if (!prev[name]) return prev;
      const next = { ...prev };
      delete next[name];
      return next;
    });
  }

  function handleBlur(e) {
    setTouched((t) => ({ ...t, [e.target.name]: true }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setFormError('');
    setTouched({ name: true, email: true, age: true, course: true });
    if (Object.keys(clientErrors).length > 0) return;

    const payload = {
      name: values.name.trim(),
      email: values.email.trim(),
      age: Number(values.age),
      course: values.course.trim(),
    };

    setSaving(true);
    try {
      if (isEdit) {
        await updateStudent(id, payload);
      } else {
        await addStudent(payload);
      }
      navigate('/', {
        state: { message: isEdit ? `${payload.name} was updated.` : `${payload.name} was added.` },
      });
    } catch (err) {
      setServerErrors(err.fieldErrors ?? {});
      if (!err.fieldErrors || Object.keys(err.fieldErrors).length === 0) {
        setFormError(err.message);
      }
      setSaving(false);
    }
  }

  if (loading) return <p className="muted">Loading…</p>;

  return (
    <section>
      <div className="page-head">
        <h1>{isEdit ? 'Edit student' : 'Add student'}</h1>
      </div>

      {formError && (
        <div className="alert alert-error" role="alert">
          {formError}
        </div>
      )}

      <form className="card form" onSubmit={handleSubmit} noValidate>
        <Field label="Full name" name="name" value={values.name} error={errorFor('name')}
               onChange={handleChange} onBlur={handleBlur} autoComplete="name" />
        <Field label="Email" name="email" type="email" value={values.email} error={errorFor('email')}
               onChange={handleChange} onBlur={handleBlur} autoComplete="email" />
        <Field label="Age" name="age" type="number" value={values.age} error={errorFor('age')}
               onChange={handleChange} onBlur={handleBlur} min="15" max="100" />
        <Field label="Course" name="course" value={values.course} error={errorFor('course')}
               onChange={handleChange} onBlur={handleBlur} />

        <div className="form-actions">
          <button className="btn btn-primary" type="submit" disabled={saving}>
            {saving ? 'Saving…' : isEdit ? 'Save changes' : 'Add student'}
          </button>
          <Link className="btn" to="/">
            Cancel
          </Link>
        </div>
      </form>
    </section>
  );
}

function Field({ label, name, error, ...inputProps }) {
  const inputId = `field-${name}`;
  const errorId = `${inputId}-error`;
  return (
    <div className={`field${error ? ' has-error' : ''}`}>
      <label htmlFor={inputId}>{label}</label>
      <input
        id={inputId}
        name={name}
        aria-invalid={Boolean(error)}
        aria-describedby={error ? errorId : undefined}
        {...inputProps}
      />
      {error && (
        <span id={errorId} className="field-error">
          {error}
        </span>
      )}
    </div>
  );
}
