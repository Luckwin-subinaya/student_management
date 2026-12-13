import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { apiRequest } from "../api";
import StudentManagement from "./StudentManagement.jsx";
import { DetailItem, Field, Modal, PageHeading } from "./UIComponents.jsx";

export default function Dashboard({
  role,
  students,
  department,
  refreshStudents,
  setNotice,
}) {
  if (role === "USER") {
    return <StudentDashboard />;
  }
  if (role === "DEPARTMENT_ADMIN") {
    return (
      <DepartmentAdminDashboard
        students={students}
        department={department}
        refreshStudents={refreshStudents}
        setNotice={setNotice}
      />
    );
  }
  return <SuperAdminDashboard />;
}

function StudentDashboard() {
  const [student, setStudent] = useState(null);
  const [announcements, setAnnouncements] = useState([]);
  const [unreadAnnouncements, setUnreadAnnouncements] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [attendanceOpen, setAttendanceOpen] = useState(false);
  const [attendanceSemestersLoading, setAttendanceSemestersLoading] = useState(false);
  const [attendanceReportLoading, setAttendanceReportLoading] = useState(false);
  const [attendanceError, setAttendanceError] = useState("");
  const [attendanceSemesters, setAttendanceSemesters] = useState([]);
  const [selectedAttendanceSemester, setSelectedAttendanceSemester] = useState("");
  const [attendanceReport, setAttendanceReport] = useState(null);

  async function showAttendanceReport() {
    setAttendanceOpen(true);
    setAttendanceSemestersLoading(true);
    setAttendanceError("");
    setAttendanceSemesters([]);
    setSelectedAttendanceSemester("");
    setAttendanceReport(null);

    try {
      const semesters = await apiRequest("/api/attendance/me/semesters");
      setAttendanceSemesters(semesters);
    } catch (requestError) {
      setAttendanceError(requestError.message);
    } finally {
      setAttendanceSemestersLoading(false);
    }
  }

  async function loadAttendanceSemester(semesterId) {
    setSelectedAttendanceSemester(semesterId);
    setAttendanceReport(null);
    setAttendanceError("");
    if (!semesterId) return;

    setAttendanceReportLoading(true);
    try {
      const report = await apiRequest(
        `/api/attendance/me/semester/${semesterId}`
      );
      setAttendanceReport(report);
    } catch (requestError) {
      setAttendanceError(requestError.message);
    } finally {
      setAttendanceReportLoading(false);
    }
  }

  useEffect(() => {
    let active = true;
    Promise.all([
      apiRequest("/students/me"),
      apiRequest("/api/announcements"),
    ])
      .then(([studentDetails, messages]) => {
        if (active) {
          setStudent(studentDetails);
          setAnnouncements(messages);
          const readIds = new Set(getReadAnnouncementIds(studentDetails.id));
          setUnreadAnnouncements(
            messages.filter((announcement) => !readIds.has(String(announcement.id)))
          );
        }
      })
      .catch((requestError) => {
        if (active) setError(requestError.message);
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => {
      active = false;
    };
  }, []);

  function dismissAnnouncements() {
    if (student) {
      const readIds = new Set(getReadAnnouncementIds(student.id));
      unreadAnnouncements.forEach(({ id }) => readIds.add(String(id)));
      localStorage.setItem(
        `student-announcements-read-${student.id}`,
        JSON.stringify([...readIds])
      );
    }
    setUnreadAnnouncements([]);
  }

  return (
    <>
      {unreadAnnouncements.length > 0 && (
        <Modal onClose={dismissAnnouncements} labelledBy="new-announcements-title">
          <div className="modal-heading">
            <div>
              <span className="eyebrow">NEW DEPARTMENT UPDATE</span>
              <h2 id="new-announcements-title">
                {unreadAnnouncements.length === 1
                  ? "New announcement"
                  : `${unreadAnnouncements.length} new announcements`}
              </h2>
            </div>
            <button
              className="icon-button"
              type="button"
              aria-label="Close announcements"
              onClick={dismissAnnouncements}
            >
              ×
            </button>
          </div>
          <div className="announcement-popup-list">
            {unreadAnnouncements.map((announcement) => (
              <article className="announcement-card" key={announcement.id}>
                <p>{announcement.message}</p>
                <small>
                  {announcement.postedBy} · {new Date(announcement.createdAt).toLocaleString()}
                </small>
              </article>
            ))}
          </div>
          <div className="modal-actions">
            <button
              className="button button-primary"
              type="button"
              onClick={dismissAnnouncements}
            >
              Got it
            </button>
          </div>
        </Modal>
      )}
      <PageHeading
        title="Student dashboard"
        description="Your student details and latest department messages."
        action={
          <>
            <button
              className="button button-secondary"
              type="button"
              onClick={showAttendanceReport}
            >
              Attendance report
            </button>
            <Link className="button button-primary" to="/courses">
              Browse courses
            </Link>
          </>
        }
      />
      {error && <p className="field-error" role="alert">{error}</p>}
      {loading ? (
        <p className="panel page-state">Loading your dashboard…</p>
      ) : student && (
        <section className="panel dashboard-panel">
          <div className="section-heading">
            <div>
              <h2>My details</h2>
              <p>Your account is linked to this student record.</p>
            </div>
          </div>
          <div className="detail-grid dashboard-details">
            <DetailItem label="Name" value={student.name} />
            <DetailItem label="Register number" value={student.registerNumber} />
            <DetailItem label="Department" value={student.department} />
            <DetailItem label="Email" value={student.email} />
            <DetailItem label="CGPA" value={Number(student.cgpa).toFixed(2)} />
          </div>
        </section>
      )}

      <section className="panel results-panel">
        <div className="section-heading">
          <div>
            <h2>Department messages</h2>
            <p>Updates shared by your department admin.</p>
          </div>
        </div>
        {loading ? (
          <p className="page-state">Loading messages…</p>
        ) : announcements.length ? (
          <AnnouncementList announcements={announcements} />
        ) : (
          <p className="page-state">There are no department messages yet.</p>
        )}
      </section>

      {attendanceOpen && (
        <Modal
          onClose={() => setAttendanceOpen(false)}
          labelledBy="attendance-report-title"
        >
          <div className="modal-heading">
            <div>
              <h2 id="attendance-report-title">Attendance report</h2>
              <p>Your attendance percentage by semester.</p>
            </div>
            <button
              className="button button-secondary"
              type="button"
              onClick={() => setAttendanceOpen(false)}
            >
              Close
            </button>
          </div>

          {attendanceSemestersLoading && (
            <p className="page-state">Loading semesters…</p>
          )}
          {attendanceError && (
            <p className="field-error" role="alert">{attendanceError}</p>
          )}

          {!attendanceSemestersLoading && !attendanceError && attendanceSemesters.length > 0 && (
            <label className="form-field">
              <span>Select semester</span>
              <select
                value={selectedAttendanceSemester}
                onChange={(event) => loadAttendanceSemester(event.target.value)}
              >
                <option value="">Choose a semester</option>
                {attendanceSemesters.map((semester) => (
                  <option key={semester.id} value={semester.id}>
                    Semester {semester.semesterNumber} · {semester.academicYear}
                  </option>
                ))}
              </select>
            </label>
          )}

          {!attendanceSemestersLoading && !attendanceError && attendanceSemesters.length === 0 && (
            <p className="page-state">No semester attendance is available yet.</p>
          )}

          {attendanceReportLoading && (
            <p className="page-state">Loading attendance…</p>
          )}

          {!attendanceReportLoading && attendanceReport && (
            <section aria-label="Selected semester attendance">
              <h3>
                Semester {attendanceReport.semesterNumber} · {attendanceReport.academicYear}
              </h3>
              <p>
                Semester cumulative attendance:{" "}
                <strong>{Number(attendanceReport.semesterPercentage).toFixed(2)}%</strong>
              </p>

              {attendanceReport.monthlyCumulative.length === 0 ? (
                <p className="page-state">
                  Month-by-month history is unavailable for this previously uploaded semester.
                  The overall semester percentage is shown above.
                </p>
              ) : (
                <div>
                  <h3>Month-wise cumulative attendance</h3>
                  <p>
                    Each value includes all earlier semester attendance. Separate month history
                    is available for uploads tracked since this feature was added.
                  </p>
                  {attendanceReport.monthlyCumulative.map((item) => {
                    const percentage = Number(item.cumulativePercentage);
                    const barWidth = Number.isFinite(percentage)
                      ? Math.max(0, Math.min(100, percentage))
                      : 0;

                    return (
                      <div key={item.month} style={{ margin: "16px 0" }}>
                        <div style={{ display: "flex", justifyContent: "space-between" }}>
                          <strong>Cumulative through {item.month}</strong>
                          <span>
                            {Number.isFinite(percentage) ? `${percentage.toFixed(2)}%` : "—"}
                          </span>
                        </div>
                        <div
                          role="progressbar"
                          aria-label={`Cumulative attendance through ${item.month}`}
                          aria-valuemin="0"
                          aria-valuemax="100"
                          aria-valuenow={barWidth}
                          style={{
                            height: "14px",
                            marginTop: "8px",
                            overflow: "hidden",
                            borderRadius: "7px",
                            background: "#e8e9f0",
                          }}
                        >
                          <div
                            style={{
                              width: `${barWidth}%`,
                              height: "100%",
                              background: "#635bdb",
                            }}
                          />
                        </div>
                      </div>
                    );
                  })}
                </div>
              )}
            </section>
          )}
        </Modal>
      )}
    </>
  );
}

function getReadAnnouncementIds(studentId) {
  try {
    const savedIds = JSON.parse(
      localStorage.getItem(`student-announcements-read-${studentId}`) || "[]"
    );
    return Array.isArray(savedIds) ? savedIds.map(String) : [];
  } catch {
    return [];
  }
}

function DepartmentAdminDashboard({
  students,
  department,
  refreshStudents,
  setNotice,
}) {
  const [semesters, setSemesters] = useState([]);
  const [attendance, setAttendance] = useState([]);
  const [announcements, setAnnouncements] = useState([]);
  const [message, setMessage] = useState("");
  const [loading, setLoading] = useState(true);
  const [sending, setSending] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    Promise.all([
      apiRequest("/api/semesters"),
      apiRequest("/api/attendance/students"),
      apiRequest("/api/announcements"),
    ])
      .then(([semesterResults, attendanceResults, messages]) => {
        if (active) {
          setSemesters(semesterResults);
          setAttendance(attendanceResults);
          setAnnouncements(messages);
        }
      })
      .catch((requestError) => {
        if (active) setError(requestError.message);
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => {
      active = false;
    };
  }, []);

  async function broadcast(event) {
    event.preventDefault();
    setError("");
    setSending(true);

    try {
      const created = await apiRequest("/api/announcements", {
        method: "POST",
        body: JSON.stringify({ message: message.trim() }),
      });
      setAnnouncements((current) => [created, ...current]);
      setMessage("");
      setNotice("Department message sent.");
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setSending(false);
    }
  }

  const semesterNumbers = [...new Set(
    semesters.map((semester) => semester.semesterNumber)
  )].sort((a, b) => a - b);

  return (
    <>
      <PageHeading
        title="Department dashboard"
        description="Manage your department, students, attendance, and announcements."
        action={
          <Link className="button button-secondary" to="/attendance">
            Manage attendance
          </Link>
        }
      />

      {error && <p className="field-error" role="alert">{error}</p>}

      <section className="panel dashboard-panel">
        <div className="section-heading">
          <div>
            <h2>Department details</h2>
            <p>Your assigned department.</p>
          </div>
        </div>
        {loading ? (
          <p className="page-state">Loading department…</p>
        ) : department ? (
          <div className="detail-grid dashboard-details">
            <DetailItem label="Department" value={department.name} />
          </div>
        ) : null}
      </section>

      <div className="stats-grid dashboard-stats">
        <div className="stat-card">
          <p>Students</p>
          <strong>{students.length}</strong>
          <small>In your department</small>
        </div>
        <div className="stat-card">
          <p>Semesters</p>
          <strong>{semesters.length}</strong>
          <small>Attendance records</small>
        </div>
        <div className="stat-card">
          <p>Department messages</p>
          <strong>{announcements.length}</strong>
          <small>Shared with your students</small>
        </div>
      </div>

      <section className="panel dashboard-panel">
        <div className="section-heading">
          <div>
            <h2>Broadcast a message</h2>
            <p>Students in your department will see this on their dashboard.</p>
          </div>
        </div>
        <form className="student-form dashboard-form" onSubmit={broadcast}>
          <Field label="Message">
            <textarea
              maxLength="1000"
              rows="4"
              required
              value={message}
              onChange={(event) => setMessage(event.target.value)}
              placeholder="Write an announcement for your students"
            />
          </Field>
          <button className="button button-primary" type="submit" disabled={sending}>
            {sending ? "Sending…" : "Send to department"}
          </button>
        </form>
      </section>

      <section className="panel dashboard-panel">
        <div className="section-heading">
          <div>
            <h2>Attendance overview</h2>
            <p>Monthly attendance percentages for your students.</p>
          </div>
          <Link className="text-link" to="/attendance">Open attendance</Link>
        </div>
        {loading ? (
          <p className="page-state">Loading attendance…</p>
        ) : (
          <div className="table-scroll">
            <table className="student-table">
              <thead>
                <tr>
                  <th>Register number</th>
                  <th>Student</th>
                  {semesterNumbers.map((number) => (
                    <th key={number}>Semester {number}</th>
                  ))}
                </tr>
              </thead>
              <tbody>
                {attendance.map((item) => (
                  <tr key={item.id}>
                    <td>{item.registerNumber || "—"}</td>
                    <td>{item.name}</td>
                    {semesterNumbers.map((number) => {
                      const percentage = item.semesterAttendance?.[`sem${number}`];
                      return (
                        <td key={number}>
                          {percentage == null ? "—" : `${percentage}%`}
                        </td>
                      );
                    })}
                  </tr>
                ))}
                {!attendance.length && (
                  <tr>
                    <td colSpan={2 + semesterNumbers.length}>
                      No attendance records yet.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        )}
      </section>

      <StudentManagement
        students={students}
        canManage={Boolean(department)}
        departmentId={department?.id}
        departmentName={department?.name}
        refreshStudents={refreshStudents}
        setNotice={setNotice}
      />

      <section className="panel results-panel">
        <div className="section-heading">
          <div>
            <h2>Recent department messages</h2>
            <p>Announcements visible to your students.</p>
          </div>
        </div>
        {loading ? (
          <p className="page-state">Loading messages…</p>
        ) : announcements.length ? (
          <AnnouncementList announcements={announcements} />
        ) : (
          <p className="page-state">No messages have been sent yet.</p>
        )}
      </section>
    </>
  );
}

function SuperAdminDashboard() {
  return (
    <>
      <PageHeading
        title="Superadmin dashboard"
        description="Manage the departments, department admins, and courses in the system."
      />
      <div className="quick-links dashboard-quick-links">
        <Link className="quick-card" to="/department-admins">
          <span className="quick-icon">♙</span>
          <span>
            <strong>Departments and admins</strong>
            <small>Create departments and assign their admins.</small>
          </span>
          <span className="row-arrow">→</span>
        </Link>
        <Link className="quick-card" to="/admin/courses">
          <span className="quick-icon">▤</span>
          <span>
            <strong>Course management</strong>
            <small>Create courses and allocate seats by department.</small>
          </span>
          <span className="row-arrow">→</span>
        </Link>
      </div>
    </>
  );
}

function AnnouncementList({ announcements }) {
  return (
    <div className="announcement-list">
      {announcements.map((announcement) => (
        <article className="announcement-card" key={announcement.id}>
          <p>{announcement.message}</p>
          <small>
            {announcement.postedBy} · {new Date(announcement.createdAt).toLocaleString()}
          </small>
        </article>
      ))}
    </div>
  );
}
