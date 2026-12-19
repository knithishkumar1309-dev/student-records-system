// Thin wrapper around the Java REST API.
// In dev, Vite proxies /api to http://localhost:8080 (see vite.config.js).
// For a separate deployment set VITE_API_URL, e.g. http://localhost:8080
const BASE = `${import.meta.env.VITE_API_URL ?? ''}/api/students`;

export class ApiError extends Error {
  constructor(message, status, fieldErrors = {}) {
    super(message);
    this.status = status;
    this.fieldErrors = fieldErrors; // { fieldName: "message" } from server validation
  }
}

async function request(path, options) {
  let response;
  try {
    response = await fetch(`${BASE}${path}`, {
      headers: { 'Content-Type': 'application/json' },
      ...options,
    });
  } catch {
    throw new ApiError('Cannot reach the server. Is the Java backend running on port 8080?', 0);
  }

  if (response.status === 204) {
    return null;
  }

  let data = null;
  try {
    data = await response.json();
  } catch {
    // non-JSON body; fall through to the generic error below
  }

  if (!response.ok) {
    throw new ApiError(data?.message ?? `Request failed (${response.status})`, response.status, data?.errors ?? {});
  }
  return data;
}

export const getStudents = () => request('');
export const getStudent = (id) => request(`/${id}`);
export const addStudent = (student) => request('', { method: 'POST', body: JSON.stringify(student) });
export const updateStudent = (id, student) =>
  request(`/${id}`, { method: 'PUT', body: JSON.stringify(student) });
export const deleteStudent = (id) => request(`/${id}`, { method: 'DELETE' });
