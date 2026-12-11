import { useState } from "react";
import { Field, PageHeading } from "./UIComponents.jsx";

const MONTHS = ["January", "February", "March", "April", "May", "June", "July",
  "August", "September", "October", "November", "December"];

export default function Attendance() {
  const [login, setLogin] = useState({ username: "", password: "" });
  const [token, setToken] = useState("");
  const [semesters, setSemesters] = useState([]);
  const [students, setStudents] = useState([]);
  const [selectedId, setSelectedId] = useState(null);
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({ semesterNumber: 1, departmentId: "", academicYear: "2026-2027", requiredMonths: 4 });
  const [month, setMonth] = useState("July");
  const [file, setFile] = useState(null);
  const [message, setMessage] = useState("");
  const emptyStudent = { registerNumber: "", name: "", departmentId: "", cgpa: "", email: "" };
  const [student, setStudent] = useState(emptyStudent);

  async function api(path, options = {}, auth = token) {
    const headers = { ...options.headers };
    if (auth) headers.Authorization = `Bearer ${auth}`;
    const response = await fetch(path, { ...options, headers });
    const body = await response.json().catch(() => null);
    if (!response.ok) throw new Error(body?.detail || `Request failed (${response.status})`);
    return body;
  }

  const json = (method, data) => ({
    method, headers: { "Content-Type": "application/json" }, body: JSON.stringify(data),
  });

  async function load(auth = token) {
    const [sems, studs] = await Promise.all([
      api("/api/semesters", {}, auth), api("/api/attendance/students", {}, auth)]);
    setSemesters(sems);
    setStudents(studs);
  }

  async function run(action, success = "") {
    setMessage("");
    try {
      await action();
      setMessage(success);
    } catch (error) {
      setMessage(error.message);
    }
  }

  function signIn(event) {
    event.preventDefault();
    run(async () => {
      const result = await api("/auth/login", json("POST", login), "");
      await load(result.accessToken);
      setToken(result.accessToken);
    });
  }

  function createSemester(event) {
    event.preventDefault();
    run(async () => {
      await api("/api/semesters", json("POST", form));
      await load();
      setShowForm(false);
    }, "Semester created");
  }

  function upload(event) {
    event.preventDefault();
    if (!file) return setMessage("Choose a CSV file");
    const data = new FormData();
    data.append("file", file);
    run(async () => {
      await api(`/api/semesters/${selectedId}/upload?month=${month}`, { method: "POST", body: data });
      await load();
    }, `${month} uploaded`);
  }

  function addStudent(event) {
    event.preventDefault();
    run(async () => {
      await api("/students-api", json("POST", student));
      await load();
      setStudent(emptyStudent);
    }, "Student added");
  }

  if (!token) {
    return (
      <form className="student-form panel" onSubmit={signIn}>
        <h2>Department admin login</h2>
        <Field label="Username">
          <input value={login.username} onChange={(e) => setLogin({ ...login, username: e.target.value })} />
        </Field>
        <Field label="Password">
          <input type="password" value={login.password} onChange={(e) => setLogin({ ...login, password: e.target.value })} />
        </Field>
        {message && <p className="field-error">{message}</p>}
        <button className="button button-primary">Login</button>
      </form>
    );
  }

  // one column per semester that has been added
  const sems = [...new Set(semesters.map((s) => s.semesterNumber))].sort();
  const selected = semesters.find((s) => s.id === selectedId);
  const input = (key, label, type = "number") => (
    <Field label={label}>
      <input type={type} required value={form[key]}
        onChange={(e) => setForm({ ...form, [key]: e.target.value })} />
    </Field>
  );

  return (
    <>
      <PageHeading title="Attendance" action={
        <button className="button button-primary" onClick={() => setShowForm(!showForm)}>+ Add Semester</button>
      } />
      {message && <p className="demo-message">{message}</p>}

      {showForm && (
        <form className="student-form panel" onSubmit={createSemester}>
          {input("semesterNumber", "Semester (1-8)")}
          {input("departmentId", "Your department ID")}
          {input("academicYear", "Academic year", "text")}
          {input("requiredMonths", "Required months")}
          <button className="button button-primary">Create</button>
        </form>
      )}

      <div className="student-controls">
        {semesters.map((s) => (
          <button key={s.id} className="panel" onClick={() => setSelectedId(s.id)}>
            <strong>Semester {s.semesterNumber}</strong><br />
            {s.department} ({s.academicYear})<br />
            Uploaded {s.uploadedCount} of {s.requiredMonths}<br />
            {s.status === "COMPLETED" ? "Completed" : "In Progress"}
          </button>
        ))}
      </div>

      {selected && (
        <form className="student-form panel" onSubmit={upload}>
          <h3>Semester {selected.semesterNumber} uploads</h3>
          <progress max={selected.requiredMonths} value={selected.uploadedCount} />
          <p>Done: {selected.uploadedMonths.join(", ") || "none"}</p>
          {selected.status !== "COMPLETED" && (
            <>
              <select value={month} onChange={(e) => setMonth(e.target.value)}>
                {MONTHS.map((m) => (
                  <option key={m} disabled={selected.uploadedMonths.includes(m.toUpperCase())}>{m}</option>
                ))}
              </select>
              <input type="file" accept=".csv" onChange={(e) => setFile(e.target.files[0])} />
              <button className="button button-primary">Upload CSV</button>
            </>
          )}
        </form>
      )}

      <form className="student-form panel" onSubmit={addStudent}>
        <h3>Add student</h3>
        {[["registerNumber", "Register number", "text"], ["name", "Name", "text"],
          ["departmentId", "Department ID", "number"], ["cgpa", "CGPA", "number"],
          ["email", "Email", "email"]].map(([key, label, type]) => (
          <Field key={key} label={label}>
            <input type={type} step="any" required value={student[key]}
              onChange={(e) => setStudent({ ...student, [key]: e.target.value })} />
          </Field>
        ))}
        <button className="button button-primary">Add student</button>
      </form>

      <div className="table-scroll">
        <table className="student-table">
          <thead>
            <tr><th>Register Number</th><th>Name</th>{sems.map((n) => <th key={n}>Sem {n}</th>)}</tr>
          </thead>
          <tbody>
            {students.map((s) => (
              <tr key={s.id}>
                <td>{s.registerNumber || "-"}</td>
                <td>{s.name}</td>
                {sems.map((n) => {
                  const value = s.semesterAttendance[`sem${n}`];
                  return <td key={n}>{value == null ? "-" : `${value}%`}</td>;
                })}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  );
}
