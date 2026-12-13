
import { useState } from "react";
import { apiRequest } from "../api";
import { Field, Modal, PageHeading } from "./UIComponents";
import StudentTable from "./StudentTable";

export default function StudentManagement({
  students,
  canManage,
  refreshStudents,
  setNotice,
  departmentId,
  departmentName,
}) {
  const [search, setSearch] = useState("");
  const [department, setDepartment] = useState("");
  const [selected, setSelected] = useState(undefined);
  const [deleted, setDeleted] = useState(null);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  const filtered = students.filter(s =>
    (s.name.toLowerCase().includes(search.toLowerCase()) ||
      s.email.toLowerCase().includes(search.toLowerCase())) &&
    (!department || Number(s.departmentId) === Number(department))
  );
  const departments = [...new Map(
    students.map((student) => [
      student.departmentId,
      student.department || `Department ${student.departmentId}`,
    ])
  )];

  async function save(data) {
    setSaving(true);
    setError("");
    try {
      await apiRequest(
        selected ? `/students/id/${selected.id}` : "/students",
        {
          method: selected ? "PUT" : "POST",
          body: JSON.stringify(data),
        }
      );
      if (await refreshStudents()) {
        setNotice(selected ? "Student updated successfully." : "Student added successfully.");
        setSelected(undefined);
      }
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setSaving(false);
    }
  }

  async function remove() {
    setError("");
    try {
      await apiRequest(`/students/id/${deleted.id}`, { method: "DELETE" });
      if (await refreshStudents()) {
        setNotice("Student deleted successfully.");
        setDeleted(null);
      }
    } catch (requestError) {
      setError(requestError.message);
    }
  }

  return (
    <>
      <PageHeading
        title="Students"
        description={canManage
          ? "View and manage your student records."
          : "View student records."}
        action={canManage && (
          <button className="button button-primary" onClick={() => {
            setError("");
            setSelected(null);
          }}>
            + Add Student
          </button>
        )}
      />

      <div className="student-controls">
        <input className="student-search"
          placeholder="Search by name or email"
          value={search}
          onChange={e => setSearch(e.target.value)}
        />

        <select className="student-filter"
          value={department}
          onChange={e => setDepartment(e.target.value)}>
          <option value="">All Departments</option>
          {departments.map(([id, name]) =>
            <option key={id} value={id}>{name}</option>
          )}
        </select>
      </div>

      <StudentTable
        students={filtered}
        onEdit={(student) => {
          setError("");
          setSelected(student);
        }}
        onDelete={(student) => {
          setError("");
          setDeleted(student);
        }}
        showActions={canManage}
        emptyTitle="No students found"
        emptyDetail="No matching records were returned by the server."
      />

      {selected !== undefined && (
        <StudentForm
          student={selected}
          departments={departments}
          departmentId={departmentId}
          departmentName={departmentName}
          error={error}
          saving={saving}
          onSave={save}
          onClose={() => setSelected(undefined)}
        />
      )}

      {deleted && (
        <Modal onClose={() => setDeleted(null)}>
          <h2>Delete {deleted.name}?</h2>
          {error && <p className="field-error" role="alert">{error}</p>}
          <div className="modal-actions">
            <button className="button button-danger" onClick={remove}>
              Yes, Delete
            </button>
            <button className="button button-secondary"
              onClick={() => setDeleted(null)}>
              Cancel
            </button>
          </div>
        </Modal>
      )}
    </>
  );
}

function StudentForm({
  student,
  departments,
  departmentId,
  departmentName,
  error,
  saving,
  onSave,
  onClose,
}) {
  const [form, setForm] = useState({
    name: student?.name || "",
    email: student?.email || "",
    departmentId: student
      ? String(student.departmentId)
      : departmentId != null ? String(departmentId) : "",
    cgpa: student ? String(student.cgpa) : "",
    registerNumber: student?.registerNumber || "",
    password: "",
  });
  const assignedDepartment = student?.department || departmentName;

  function update(e) {
    setForm({ ...form, [e.target.name]: e.target.value });
  }

  function submit(e) {
    e.preventDefault();
    if (!form.name.trim() || !form.email.trim() ||
        !form.departmentId || form.cgpa === "" || !form.registerNumber.trim() ||
        !Number.isFinite(Number(form.cgpa)) ||
        Number(form.cgpa) < 0 ||
        !/^\d{2}[A-Za-z]{2,6}\d{2}$/.test(form.registerNumber.trim()) ||
        (!student && !/^(?=.*[A-Z])(?=.*\d)(?=.*[^A-Za-z0-9\s]).{12,64}$/.test(form.password))) {
      return;
    }
    if (Number(form.departmentId) < 1 || !Number.isInteger(Number(form.departmentId))) {
      return;
    }

    onSave({
      name: form.name.trim(),
      email: form.email.trim(),
      departmentId: Number(form.departmentId),
      cgpa: Number(form.cgpa),
      registerNumber: form.registerNumber.trim(),
      ...(!student && { password: form.password }),
    });
  }

  return (
    <Modal onClose={onClose}>
      <h2>{student ? "Edit Student" : "Add Student"}</h2>

      <form className="student-form" onSubmit={submit}>
        <Field label="Name">
          <input name="name" placeholder="Enter name"
            minLength="2" maxLength="50" required
            value={form.name} onChange={update} />
        </Field>

        <Field label="Email">
          <input name="email" type="email" placeholder="Enter email"
            maxLength="100" required
            value={form.email} onChange={update} />
        </Field>

        {departmentId != null ? (
          <Field label="Department">
            <input type="text" readOnly value={assignedDepartment || "Assigned department"} />
            <small>Students are assigned to your department automatically.</small>
          </Field>
        ) : (
          <Field label="Department ID">
            <input name="departmentId" type="number" min="1" step="1"
              required value={form.departmentId} onChange={update} />
            {departments.length > 0 && (
              <small>Available: {departments.map(([id, name]) => `${name} (${id})`).join(", ")}</small>
            )}
          </Field>
        )}

        <Field label="CGPA">
          <input name="cgpa" type="number" min="0" step="0.01" required
            value={form.cgpa} onChange={update} />
        </Field>

        <Field label="Register number">
          <input name="registerNumber" placeholder="e.g. 23CS01"
            maxLength="30" pattern="^\d{2}[A-Za-z]{2,6}\d{2}$" required
            value={form.registerNumber} onChange={update} />
        </Field>

        {!student && (
          <Field label="Student login password">
            <input
              name="password"
              type="password"
              autoComplete="new-password"
              minLength="12"
              maxLength="64"
              required
              value={form.password}
              onChange={update}
              pattern="(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9\s]).{12,64}"
              title="Use 12–64 characters, including an uppercase letter, a number, and a special symbol."
            />
            <small>The student will use their email and this password to sign in.</small>
          </Field>
        )}

        {error && <p className="field-error form-error" role="alert">{error}</p>}
        <div className="modal-actions">
          <button className="button button-primary" type="submit" disabled={saving}>
            {saving ? "Saving…" : "Save Student"}
          </button>
          <button className="button button-secondary"
            type="button" onClick={onClose}>
            Cancel
          </button>
        </div>
      </form>
    </Modal>
  );
}
