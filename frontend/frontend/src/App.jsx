import { useCallback, useEffect, useState } from "react";
import {
  BrowserRouter, Link, NavLink, Navigate,
  Route, Routes, useParams
} from "react-router-dom";
import {
  apiRequest, clearAccessToken, getAccessToken, getTokenSubject, hasRole, setAccessToken
} from "./api";
import StudentManagement from "./components/StudentManagement";
import FindStudent from "./components/FindStudent";
import Courses from "./components/Courses";
import Attendance from "./components/Attendance";
import DepartmentAdminManagement from "./components/DepartmentAdminManagement";
import AdminCourseManagement from "./components/AdminCourseManagement";
import Login from "./components/Login";
import Dashboard from "./components/Dashboard";
import { StudentAvatar, DetailItem } from "./components/UIComponents";
import "./App.css";

export default function App() {
  return (
    <BrowserRouter>
      <StudentPortal />
    </BrowserRouter>
  );
}

function StudentPortal() {
  const [token, setToken] = useState(getAccessToken);
  const [showLogoutDialog, setShowLogoutDialog] = useState(false);
  const [isSigningOut, setIsSigningOut] = useState(false);
  const [students, setStudents] = useState([]);
  const [department, setDepartment] = useState(null);
  const [loading, setLoading] = useState(() =>
    Boolean(getAccessToken() && hasRole(getAccessToken(), "DEPARTMENT_ADMIN"))
  );
  const [loadError, setLoadError] = useState("");
  const [notice, setNotice] = useState("");
  const canManage = hasRole(token, "DEPARTMENT_ADMIN");
  const canEnrollCourses = hasRole(token, "USER");
  const isSuperAdmin = hasRole(token, "SUPERADMIN");
  const username = getTokenSubject(token);
  const roleLabel = isSuperAdmin
    ? "Superadmin"
    : canManage
      ? "Department admin"
      : canEnrollCourses
        ? "Student"
        : "";

  const refreshStudents = useCallback(async () => {
    if (!getAccessToken()) {
      setStudents([]);
      setDepartment(null);
      setLoading(false);
      return false;
    }

    setLoading(true);
    setLoadError("");
    try {
      const [studentResults, departmentDetails] = await Promise.all([
        apiRequest("/students"),
        apiRequest("/api/department/me"),
      ]);
      setStudents(studentResults);
      setDepartment(departmentDetails);
      return true;
    } catch (error) {
      setLoadError(error.message);
      return false;
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    if (!token || !canManage) return undefined;
    let active = true;

    Promise.all([
      apiRequest("/students"),
      apiRequest("/api/department/me"),
    ])
      .then(([studentResults, departmentDetails]) => {
        if (active) {
          setStudents(studentResults);
          setDepartment(departmentDetails);
          setLoadError("");
        }
      })
      .catch((error) => {
        if (active) setLoadError(error.message);
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => {
      active = false;
    };
  }, [token, canManage]);

  useEffect(() => {
    function handleExpiredSession() {
      setToken(null);
      setStudents([]);
      setDepartment(null);
      setLoading(false);
      setNotice("Your session expired. Please sign in again.");
    }

    window.addEventListener("auth-expired", handleExpiredSession);
    return () => window.removeEventListener("auth-expired", handleExpiredSession);
  }, []);

  function handleLogin(accessToken) {
    setAccessToken(accessToken);
    setLoading(hasRole(accessToken, "DEPARTMENT_ADMIN"));
    setDepartment(null);
    setToken(accessToken);
    setLoadError("");
    setNotice("");
    return "/dashboard";
  }

async function handleLogout() {
  setIsSigningOut(true);

  let logoutError = "";

  try {
    if (getAccessToken()) {
      await apiRequest("/auth/logout", { method: "POST" });
    }
  } catch (error) {
    logoutError = error.message;
  } finally {
    clearAccessToken();
    setToken(null);
    setLoading(false);
    setDepartment(null);
    setLoadError("");
    setShowLogoutDialog(false);
    setIsSigningOut(false);

    setNotice(
      logoutError
        ? `Signed out here, but the server could not revoke the session: ${logoutError}`
        : "You have been signed out."
    );
  }
}

  const protectedPage = (page, requiredRole) => {

    if (!token) return <Navigate to="/login" replace />;
    if (!hasRole(token, requiredRole)) {
      return (
        <section className="panel page-state" role="alert">
          <h2>Access not available</h2>
          <p>This page is not available for your account.</p>
        </section>
      );
    }
    if (loading) return <p className="panel page-state">Loading students…</p>;
    if (loadError) {
      return (
        <section className="panel page-state" role="alert">
          <p>{loadError}</p>
          <button className="button button-secondary" onClick={refreshStudents}>
            Try again
          </button>
        </section>
      );
    }
    return page;
  };

  return (
    <div className={`app-shell${token ? "" : " signed-out"}`}>
      <aside className="sidebar">
        <Link to="/" className="brand">
          <span className="brand-mark">S</span>
          <span>StudentX</span>
        </Link>
        <nav className="main-nav" aria-label="Main navigation">
          {token && (
            <NavLink to="/dashboard" className={({ isActive }) => isActive ? "nav-link active" : "nav-link"}>
              <span className="nav-icon">⌂</span> Dashboard
            </NavLink>
          )}
          {isSuperAdmin && (
            <NavLink to="/department-admins" className={({ isActive }) => isActive ? "nav-link active" : "nav-link"}>
              <span className="nav-icon">♙</span> Department admins
            </NavLink>
          )}
          {isSuperAdmin && (
            <NavLink to="/admin/courses" className={({ isActive }) => isActive ? "nav-link active" : "nav-link"}>
              <span className="nav-icon">▤</span> Courses
            </NavLink>
          )}
          {canManage && (
            <>
              <NavLink to="/students" className={({ isActive }) => isActive ? "nav-link active" : "nav-link"}>
                <span className="nav-icon">▦</span> Students
              </NavLink>
              <NavLink to="/students/search" className={({ isActive }) => isActive ? "nav-link active" : "nav-link"}>
                <span className="nav-icon">⌕</span> Find Student
              </NavLink>
            </>
          )}
          {canEnrollCourses && (
            <NavLink to="/courses" className={({ isActive }) => isActive ? "nav-link active" : "nav-link"}>
              <span className="nav-icon">▤</span> Courses
            </NavLink>
          )}
          {canManage && (
            <NavLink to="/attendance" className={({ isActive }) => isActive ? "nav-link active" : "nav-link"}>
              <span className="nav-icon">◷</span> Attendance
            </NavLink>
          )}
        </nav>
      </aside>

      <main className="main-area">
        <header className="topbar">
          <div>
            <span className="eyebrow">STUDENT PORTAL</span>
            <span className="topbar-title">Student Management</span>
          </div>
          {token && (
            <div className="topbar-account">
              <span className="topbar-username">{username}</span>
              <span className="role-badge">{roleLabel}</span>
              <button className="button button-secondary" onClick={() => setShowLogoutDialog(true)}>
                Sign out
              </button>
            </div>
          )}
        </header>
        <div className="page-content">
          {notice && <div className="toast" role="status">{notice}</div>}
          <Routes>
            <Route path="/" element={
              <Navigate to={token ? "/dashboard" : "/login"} replace />
            } />
            <Route path="/dashboard" element={!token
              ? <Navigate to="/login" replace />
              : isSuperAdmin
                ? <Dashboard role="SUPERADMIN" />
                : canManage
                  ? protectedPage(
                      <Dashboard
                        role="DEPARTMENT_ADMIN"
                        students={students}
                        department={department}
                        refreshStudents={refreshStudents}
                        setNotice={setNotice}
                      />,
                      "DEPARTMENT_ADMIN"
                    )
                  : canEnrollCourses
                    ? <Dashboard role="USER" />
                    : <section className="panel page-state">
                        <h2>No dashboard available</h2>
                        <p>This account does not have access to a dashboard.</p>
                      </section>
            } />
            <Route path="/students" element={protectedPage(
              <StudentManagement
                students={students}
                canManage={canManage}
                departmentId={department?.id}
                departmentName={department?.name}
                refreshStudents={refreshStudents}
                setNotice={setNotice}
              />,
              "DEPARTMENT_ADMIN"
            )} />
            <Route path="/students/search" element={protectedPage(
              <FindStudent students={students} />,
              "DEPARTMENT_ADMIN"
            )} />
            <Route path="/students/:studentId" element={protectedPage(
              <StudentDetailsPage students={students} />,
              "DEPARTMENT_ADMIN"
            )} />
            <Route path="/courses" element={!token
              ? <Navigate to="/login" replace />
              : !canEnrollCourses
                ? <section className="panel page-state">
                    <h2>Student access required</h2>
                    <p>Course enrollment is available to student accounts.</p>
                  </section>
                : <Courses />
            } />
            <Route path="/department-admins" element={!token
              ? <Navigate to="/login" replace />
              : !isSuperAdmin
                ? <section className="panel page-state">
                    <h2>Superadmin access required</h2>
                    <p>Only superadmins can create department admin accounts.</p>
                  </section>
                : <DepartmentAdminManagement />
            } />
            <Route path="/admin/courses" element={!token
              ? <Navigate to="/login" replace />
              : !isSuperAdmin
                ? <section className="panel page-state">
                    <h2>Superadmin access required</h2>
                    <p>Only superadmins can create courses.</p>
                  </section>
                : <AdminCourseManagement />
            } />
            <Route path="/attendance" element={!token
              ? <Navigate to="/login" replace />
              : !canManage
                ? <section className="panel page-state">
                    <h2>Attendance access required</h2>
                    <p>Sign in with a department admin account to manage attendance.</p>
                  </section>
                : protectedPage(
                    <Attendance department={department} />,
                    "DEPARTMENT_ADMIN"
                  )
            } />
            <Route path="/login" element={<Login onLogin={handleLogin} />} />
            <Route path="/register" element={<Navigate to="/login" replace />} />
            <Route path="/account" element={<Navigate to="/login" replace />} />
            <Route path="*" element={<h2>Page Not Found</h2>} />
          </Routes>
          {showLogoutDialog && (
  <div
    className="logout-overlay"
    onClick={() => {
      if (!isSigningOut) setShowLogoutDialog(false);
    }}
  >
    <div
      className="logout-dialog"
      role="alertdialog"
      aria-modal="true"
      aria-labelledby="logout-title"
      aria-describedby="logout-description"
      onClick={(e) => e.stopPropagation()}
    >
      <div className="logout-icon">
        <span>↪</span>
      </div>

      <h2 id="logout-title">Sign out?</h2>

      <p id="logout-description">
        Are you sure you want to sign out of your account?
        You will need to log in again to access your dashboard.
      </p>

      <div className="logout-actions">
        <button
          className="logout-cancel"
          onClick={() => setShowLogoutDialog(false)}
          disabled={isSigningOut}
        >
          Cancel
        </button>

        <button
          className="logout-confirm"
          onClick={handleLogout}
          disabled={isSigningOut}
        >
          {isSigningOut ? "Signing out..." : "Yes, Sign out"}
        </button>
      </div>
    </div>
  </div>
)}
        </div>
      </main>
    </div>
  );
}

function StudentDetailsPage({ students }) {
  const { studentId } = useParams();
  const student = students.find((item) => item.id === Number(studentId));

  if (!student) {
    return (
      <section className="panel detail-not-found">
        <h1>Student not found</h1>
        <Link className="button button-secondary" to="/students">Back to students</Link>
      </section>
    );
  }

  return (
    <section className="panel detail-panel">
      <Link className="back-link" to="/students">← Back to students</Link>
      <div className="detail-profile">
        <StudentAvatar name={student.name} />
        <div>
          <h1>{student.name}</h1>
          <p>{student.email}</p>
        </div>
      </div>
      <div className="detail-grid">
        <DetailItem label="Student ID" value={student.id} />
        <DetailItem label="Register number" value={student.registerNumber} />
        <DetailItem label="Department" value={student.department || "—"} />
        <DetailItem label="CGPA" value={Number(student.cgpa).toFixed(2)} />
      </div>
    </section>
  );
}
