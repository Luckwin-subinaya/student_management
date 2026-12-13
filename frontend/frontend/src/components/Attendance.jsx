import { useCallback, useEffect, useState } from "react";
import { apiRequest } from "../api";
import { Field, PageHeading } from "./UIComponents.jsx";

const MONTHS = [
  "January", "February", "March", "April", "May", "June",
  "July", "August", "September", "October", "November", "December",
];

export default function Attendance({ department }) {
  const [semesters, setSemesters] = useState([]);
  const [students, setStudents] = useState([]);
  const [selectedId, setSelectedId] = useState(null);
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({
    semesterNumber: "1",
    academicYear: "2026-2027",
    requiredMonths: "4",
  });
  const [month, setMonth] = useState("July");
  const [file, setFile] = useState(null);
  const [notice, setNotice] = useState("");
  const [error, setError] = useState("");

  const load = useCallback(async () => {
    const [semesterResults, studentResults] = await Promise.all([
      apiRequest("/api/semesters"),
      apiRequest("/api/attendance/students"),
    ]);
    setSemesters(semesterResults);
    setStudents(studentResults);
  }, []);

  useEffect(() => {
    let active = true;
    Promise.all([
      apiRequest("/api/semesters"),
      apiRequest("/api/attendance/students"),
    ])
      .then(([semesterResults, studentResults]) => {
        if (active) {
          setSemesters(semesterResults);
          setStudents(studentResults);
        }
      })
      .catch((error) => {
        if (active) setError(error.message);
      });

    return () => {
      active = false;
    };
  }, []);

  async function run(action, success = "") {
    setNotice("");
    setError("");
    try {
      await action();
      if (success) setNotice(success);
    } catch (requestError) {
      setError(requestError.message);
    }
  }

  async function createSemester(event) {
    event.preventDefault();
    if (!department) {
      setError("Your department details are unavailable.");
      return;
    }

    await run(async () => {
      const created = await apiRequest("/api/semesters", {
        method: "POST",
        body: JSON.stringify({
          semesterNumber: Number(form.semesterNumber),
          departmentId: Number(department.id),
          academicYear: form.academicYear,
          requiredMonths: Number(form.requiredMonths),
        }),
      });
      await load();
      setSelectedId(created.id);
      setShowForm(false);
    }, "Semester created.");
  }

  async function upload(event) {
    event.preventDefault();
    if (!file) {
      setError("Choose a CSV file first.");
      return;
    }

    const data = new FormData();
    data.append("file", file);
    await run(async () => {
      await apiRequest(
        `/api/semesters/${selectedId}/upload?month=${encodeURIComponent(month)}`,
        { method: "POST", body: data }
      );
      await load();
      setFile(null);
    }, `${month} attendance uploaded.`);
  }

  const semesterNumbers = [...new Set(
    semesters.map((item) => item.semesterNumber)
  )].sort((a, b) => a - b);
  const selected = semesters.find((item) => item.id === selectedId);
  const semesterInput = (key, label, type = "number") => (
    <Field label={label}>
      <input
        type={type}
        min={type === "number" ? "1" : undefined}
        step={type === "number" ? "1" : undefined}
        required
        value={form[key]}
        onChange={(event) => setForm({ ...form, [key]: event.target.value })}
      />
    </Field>
  );

  return (
    <>
      <PageHeading
        title="Attendance"
        description="Create a semester, select it, then upload one CSV for each month."
        action={
          <button className="button button-secondary" onClick={() => run(load)}>
            Refresh
          </button>
        }
      />
      {notice && <p className="demo-message" role="status">{notice}</p>}
      {error && <p className="field-error" role="alert">{error}</p>}

      <section className="panel section-heading">
        <div>
          <h2>Semesters</h2>
          <p>Track uploads and completion for each semester.</p>
        </div>
        <button className="button button-primary" onClick={() => setShowForm(!showForm)}>
          {showForm ? "Cancel" : "+ Add Semester"}
        </button>
      </section>

      {showForm && (
        <form className="student-form panel account-card" onSubmit={createSemester}>
          {semesterInput("semesterNumber", "Semester (1–8)")}
          <Field label="Department">
            <input type="text" readOnly value={department?.name || ""} />
            <small>The semester will be created for your assigned department.</small>
          </Field>
          {semesterInput("academicYear", "Academic year", "text")}
          {semesterInput("requiredMonths", "Required months (1–12)")}
          <button
            className="button button-primary"
            type="submit"
            disabled={!department}
          >
            Create semester
          </button>
        </form>
      )}

      <div className="student-controls">
        {semesters.map((item) => (
          <button
            key={item.id}
            className={`panel semester-card${selectedId === item.id ? " selected" : ""}`}
            onClick={() => setSelectedId(item.id)}
          >
            <strong>Semester {item.semesterNumber}</strong>
            <span>{item.department} · {item.academicYear}</span>
            <span>Uploaded {item.uploadedCount} of {item.requiredMonths}</span>
            <span>{item.status === "COMPLETED" ? "Completed" : "In progress"}</span>
          </button>
        ))}
        {!semesters.length && (
          <p className="panel page-state">No semesters have been created yet.</p>
        )}
      </div>

      {selected && (
        <form className="student-form panel account-card" onSubmit={upload}>
          <h2>Upload attendance · Semester {selected.semesterNumber}</h2>
          <p>{selected.department} · {selected.academicYear}</p>
          <progress max={selected.requiredMonths} value={selected.uploadedCount} />
          <p>Uploaded months: {selected.uploadedMonths.join(", ") || "None"}</p>
          {selected.status !== "COMPLETED" && (
            <>
              <p className="attendance-csv-help">
                CSV columns: <code>student_id,number_of_days,present_days</code>.
                Use each student's register number as student_id. Keep the same
                students in every monthly file for this semester.
              </p>
              <p className="attendance-csv-example">
                Example: <code>STU-1001,20,18</code>
              </p>
              <Field label="Month">
                <select value={month} onChange={(event) => setMonth(event.target.value)}>
                  {MONTHS.map((item) => (
                    <option
                      key={item}
                      disabled={selected.uploadedMonths.includes(item.toUpperCase())}
                    >
                      {item}
                    </option>
                  ))}
                </select>
              </Field>
              <Field label="Attendance CSV">
                <input
                  type="file"
                  accept=".csv,text/csv"
                  key={file?.name || "empty"}
                  onChange={(event) => setFile(event.target.files[0] || null)}
                />
              </Field>
              <button className="button button-primary" type="submit">
                Upload {month} CSV
              </button>
            </>
          )}
        </form>
      )}

      <div className="table-scroll panel">
        <table className="student-table">
          <thead>
            <tr>
              <th>Register number</th>
              <th>Name</th>
              {semesterNumbers.map((number) => <th key={number}>Semester {number}</th>)}
            </tr>
          </thead>
          <tbody>
            {students.map((item) => (
              <tr key={item.id}>
                <td>{item.registerNumber || "—"}</td>
                <td>{item.name}</td>
                {semesterNumbers.map((number) => {
                  const value = item.semesterAttendance?.[`sem${number}`];
                  return <td key={number}>{value == null ? "—" : `${value}%`}</td>;
                })}
              </tr>
            ))}
            {!students.length && (
              <tr><td colSpan={2 + semesterNumbers.length}>No attendance records to show.</td></tr>
            )}
          </tbody>
        </table>
      </div>
    </>
  );
}
