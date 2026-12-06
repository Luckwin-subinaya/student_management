import { useEffect, useState } from "react";
import {
  BrowserRouter,
  Link,
  Navigate,
  NavLink,
  Route,
  Routes,
  useNavigate,
  useParams,
} from "react-router-dom";
import FindStudent from "./components/FindStudent.jsx";
import Login from "./components/Login.jsx";
import Register from "./components/Register.jsx";
import StudentManagement from "./components/StudentManagement.jsx";
import {
  DetailItem,
  EmptyState,
  PageHeading,
  StudentAvatar,
} from "./components/UIComponents.jsx";
import { INITIAL_STUDENTS, getDepartmentName } from "./data/students.js";
import "./App.css";

export default function App() {
  return (
    <BrowserRouter>
      <StudentPortal />
    </BrowserRouter>
  );
}

function StudentPortal() {
  // Keep the shared student list here and pass it to the pages that use it.
  const [students, setStudents] = useState(INITIAL_STUDENTS);
  const [notice, setNotice] = useState("");

  useEffect(() => {
    if (!notice) return undefined;

    const timerId = window.setTimeout(() => setNotice(""), 3000);
    // Clear the timer if the message changes or this component is removed.
    return () => window.clearTimeout(timerId);
  }, [notice]);

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <Link className="brand" to="/">
          <span className="brand-mark">S</span>
          <span>Student<span className="brand-light">Desk</span></span>
        </Link>

        <p className="nav-caption">WORKSPACE</p>
        <nav className="main-nav" aria-label="Main navigation">
          <NavLink to="/" end className={({ isActive }) => isActive ? "nav-link active" : "nav-link"}>
            <span className="nav-icon">⌂</span> Overview
          </NavLink>
          <NavLink to="/students" end className={({ isActive }) => isActive ? "nav-link active" : "nav-link"}>
            <span className="nav-icon">▤</span> Students
          </NavLink>
          <NavLink to="/students/search" end className={({ isActive }) => isActive ? "nav-link active" : "nav-link"}>
            <span className="nav-icon">⌕</span> Find a student
          </NavLink>
        </nav>

        <div className="sidebar-bottom">
          <div className="demo-note">
            <span className="demo-dot" />
            <div>
              <strong>Frontend demo</strong>
              <span>No backend connection</span>
            </div>
          </div>
          <NavLink to="/login" className={({ isActive }) => isActive ? "nav-link active" : "nav-link"}>
            <span className="nav-icon">◉</span> Login / Register
          </NavLink>
        </div>
      </aside>

      <main className="main-area">
        <header className="topbar">
          <div>
            <span className="eyebrow">STUDENT MANAGEMENT</span>
            <span className="topbar-title">Workspace</span>
          </div>
          <span className="demo-pill"><span className="demo-dot" /> Mock data</span>
        </header>

        <div className="page-content">
          {notice && <div className="toast" role="status">{notice}</div>}
          {/* Each route displays a separate page component. */}
          <Routes>
            <Route path="/" element={<DashboardPage students={students} />} />
            <Route
              path="/students"
              element={
                <StudentManagement
                  students={students}
                  setStudents={setStudents}
                  setNotice={setNotice}
                />
              }
            />
            <Route path="/students/search" element={<FindStudent students={students} />} />
            <Route path="/students/:studentId" element={<StudentDetailsPage students={students} />} />
            <Route path="/login" element={<Login />} />
            <Route path="/register" element={<Register />} />
            <Route path="/account" element={<Navigate to="/login" replace />} />
            <Route path="*" element={<NotFoundPage />} />
          </Routes>
        </div>
      </main>
    </div>
  );
}

function DashboardPage({ students }) {
  let totalCgpa = 0;
  const departmentIds = [];

  students.forEach((student) => {
    totalCgpa += student.cgpa;
    if (!departmentIds.includes(student.departmentId)) {
      departmentIds.push(student.departmentId);
    }
  });

  const averageCgpa = students.length
    ? (totalCgpa / students.length).toFixed(2)
    : "0.00";
  const departmentsInUse = departmentIds.length;
  const latestStudents = students.slice().reverse().slice(0, 4);

  return (
    <>
      <PageHeading
        eyebrow="OVERVIEW"
        title="Good day"
        description="A quick look at the student records in this frontend demo."
        action={<Link className="button button-primary" to="/students">View students <span>→</span></Link>}
      />

      <div className="demo-banner">
        <span className="banner-icon">i</span>
        <p>
          This page uses sample data in your browser session. Add, edit, and delete actions are demonstrations;
          nothing is sent to the Spring Boot backend.
        </p>
      </div>

      <section className="stats-grid" aria-label="Student summary">
        <StatCard label="Total students" value={students.length} detail="Student records in this demo" icon="▤" />
        <StatCard label="Average CGPA" value={averageCgpa} detail="Across visible records" icon="↗" />
        <StatCard label="Departments" value={departmentsInUse} detail="Represented in the sample" icon="⌂" />
      </section>

      <section className="panel recent-panel">
        <div className="section-heading">
          <div>
            <h2>Recently listed students</h2>
            <p>Open a record to see its details.</p>
          </div>
          <Link className="text-link" to="/students">All students <span>→</span></Link>
        </div>
        {latestStudents.length ? (
          <div className="recent-list">
            {latestStudents.map((student) => (
              <Link className="recent-row" to={`/students/${student.id}`} key={student.id}>
                <StudentAvatar name={student.name} />
                <span className="recent-name">
                  <strong>{student.name}</strong>
                  <small>{student.email}</small>
                </span>
                <span className="recent-department">{getDepartmentName(student.departmentId)}</span>
                <span className="cgpa-value">{student.cgpa.toFixed(2)}</span>
                <span className="row-arrow">→</span>
              </Link>
            ))}
          </div>
        ) : (
          <EmptyState title="No student records yet" detail="Add a student to see records here." />
        )}
      </section>

      <section className="quick-links">
        <Link to="/students" className="quick-card">
          <span className="quick-icon">＋</span>
          <span><strong>Manage students</strong><small>Add, update, or remove a record</small></span>
          <span className="row-arrow">→</span>
        </Link>
        <Link to="/students/search" className="quick-card">
          <span className="quick-icon search-icon">⌕</span>
          <span><strong>Search records</strong><small>Find by ID, name, email, or department</small></span>
          <span className="row-arrow">→</span>
        </Link>
      </section>
    </>
  );
}

function StatCard({ label, value, detail, icon }) {
  return (
    <article className="stat-card">
      <span className="stat-icon">{icon}</span>
      <p>{label}</p>
      <strong>{value}</strong>
      <small>{detail}</small>
    </article>
  );
}

function StudentDetailsPage({ students }) {
  const { studentId } = useParams();
  const student = students.find((item) => item.id === Number(studentId));
  const navigate = useNavigate();

  if (!student) {
    return (
      <section className="panel detail-not-found">
        <span className="eyebrow">STUDENT RECORD</span>
        <h1>Student not found</h1>
        <p>This ID is not in the current frontend demo data.</p>
        <button className="button button-secondary" onClick={() => navigate("/students")}>Back to students</button>
      </section>
    );
  }

  return (
    <>
      <Link to="/students" className="back-link">← Back to students</Link>
      <section className="panel detail-panel">
        <div className="detail-profile">
          <StudentAvatar name={student.name} />
          <div>
            <span className="eyebrow">STUDENT ID {student.id}</span>
            <h1>{student.name}</h1>
            <p>{student.email}</p>
          </div>
        </div>
        <div className="detail-grid">
          <DetailItem label="Department" value={getDepartmentName(student.departmentId)} />
          <DetailItem label="CGPA" value={student.cgpa.toFixed(2)} />
          <DetailItem label="Email address" value={student.email} />
          <DetailItem label="Record ID" value={student.id} />
        </div>
        <p className="detail-disclaimer">Demo record only. This detail page is not loaded from the backend.</p>
      </section>
    </>
  );
}

function NotFoundPage() {
  return (
    <section className="panel detail-not-found">
      <span className="eyebrow">PAGE NOT FOUND</span>
      <h1>This page is not here</h1>
      <p>Use the menu to return to the student workspace.</p>
      <Link className="button button-primary" to="/">Go to overview</Link>
    </section>
  );
}
