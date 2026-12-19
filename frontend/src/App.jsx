import { NavLink, Route, Routes } from 'react-router-dom';
import StudentList from './pages/StudentList.jsx';
import StudentForm from './pages/StudentForm.jsx';

export default function App() {
  return (
    <>
      <header className="topbar">
        <div className="topbar-inner">
          <span className="brand">Student Records</span>
          <nav>
            <NavLink to="/" end>
              Students
            </NavLink>
            <NavLink to="/students/new">Add student</NavLink>
          </nav>
        </div>
      </header>

      <main className="container">
        <Routes>
          <Route path="/" element={<StudentList />} />
          {/* distinct keys so the form state resets when switching between add and edit */}
          <Route path="/students/new" element={<StudentForm key="new" />} />
          <Route path="/students/:id/edit" element={<StudentForm key="edit" />} />
          <Route path="*" element={<p>Page not found.</p>} />
        </Routes>
      </main>
    </>
  );
}
