import { useState } from "react";
import {
  BrowserRouter, Link, NavLink, Navigate,
  Route, Routes, useParams
} from "react-router-dom";
import StudentManagement from "./components/StudentManagement";
import FindStudent from "./components/FindStudent";
import Attendance from "./components/Attendance";
import Login from "./components/Login";
import Register from "./components/Register";
import {
   StudentAvatar, DetailItem
} from "./components/UIComponents";
import { INITIAL_STUDENTS, getDepartmentName } from "./data/students";
import "./App.css";
export default function App() {
  return (
    <BrowserRouter>
      <StudentPortal />
    </BrowserRouter>
  );   
}
function StudentPortal() {
  const [students, setStudents] = useState(INITIAL_STUDENTS);
  const [notice, setNotice] = useState("");
  return (
    <div className="app-shell">
      <aside className="sidebar">
      <Link to="/students" className="brand">StudentDesk</Link>
        <nav className="main-nav">
          <NavLink to="/students" className={({ isActive }) => isActive ? "nav-link active" : "nav-link"}>
            Students
          </NavLink>
          <NavLink to="/students/search" className={({ isActive }) => isActive ? "nav-link active" : "nav-link"}>
            Find Student
          </NavLink>
          <NavLink to="/attendance" className={({ isActive }) => isActive ? "nav-link active" : "nav-link"}>
            Attendance
          </NavLink>
        </nav>
        <div className="sidebar-bottom">
          <NavLink to="/login" className={({ isActive }) => isActive ? "nav-link active" : "nav-link"}>
            Login / Register
          </NavLink>
        </div>
      </aside>
      <main className="main-area">
        <header className="topbar">
          <h2>Student Management</h2>
        </header>
        <div className="page-content">
          {notice && <div className="toast">{notice}</div>}          
          <Routes>
  <Route path="/" element={<Navigate to="/students" replace />} />
            <Route path="/students" element={
              <StudentManagement
                students={students}
                setStudents={setStudents}
                setNotice={setNotice}
              />
            } />
            <Route path="/students/search" element={
              <FindStudent students={students} />
            } />
            <Route path="/students/:studentId" element={
              <StudentDetailsPage students={students} />
            } />
            <Route path="/attendance" element={<Attendance />} />
            <Route path="/login" element={<Login />} />
            <Route path="/register" element={<Register />} />
            <Route path="/account" element={<Navigate to="/login" replace />} />
            <Route path="*" element={<h2>Page Not Found</h2>} />
          </Routes>
        </div>
      </main>
    </div>
  );
}
function StudentDetailsPage({ students }) {
  const { studentId } = useParams();

  const student = students.find(s => s.id === Number(studentId));

  if (!student) return <h2>Student Not Found</h2>;

  return (
    <section className="panel">
      <StudentAvatar name={student.name} />
      <h1>{student.name}</h1>

      <DetailItem label="Student ID" value={student.id} />
      <DetailItem label="Department" value={getDepartmentName(student.departmentId)} />
      <DetailItem label="CGPA" value={student.cgpa.toFixed(2)} />
      <DetailItem label="Email" value={student.email} />

      <Link to="/students">Back to Students</Link>
    </section>
  );
}


