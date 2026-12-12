
import { useState } from "react";
import { DEPARTMENTS } from "../data/students";
import { Field, Modal, PageHeading } from "./UIComponents";
import StudentTable from "./StudentTable";

export default function StudentManagement({ students, setStudents, setNotice }) {
  const [search, setSearch] = useState("");
  const [department, setDepartment] = useState("");
  const [selected, setSelected] = useState(undefined);
  const [deleted, setDeleted] = useState(null);

  const filtered = students.filter(s =>
    (s.name.toLowerCase().includes(search.toLowerCase()) ||
      s.email.toLowerCase().includes(search.toLowerCase()) ||
      s.registerNumber?.toLowerCase().includes(search.toLowerCase())) &&
    (!department || s.departmentId === Number(department))
  );

  function save(data) {
    const duplicateRegisterNumber = students.some(s =>
      s.registerNumber?.toUpperCase() === data.registerNumber &&
      s.id !== selected?.id
    );
    if (duplicateRegisterNumber) {
      alert("This register number is already used.");
      return;
    }

    if (selected) {
      setStudents(students.map(s =>
        s.id === selected.id ? { ...s, ...data } : s
      ));
      setNotice("Student updated successfully!");
    } else {
      setStudents([...students, {
        id: Math.max(0, ...students.map(s => s.id)) + 1,
        ...data
      }]);
      setNotice("Student added successfully!");
    }
    setSelected(undefined);
  }

  function remove() {
    setStudents(students.filter(s => s.id !== deleted.id));
    setNotice("Student deleted successfully!");
    setDeleted(null);
  }

  return (
    <>
      <PageHeading title="Students" action={
        <button className="button button-primary"
          onClick={() => setSelected(null)}>
          + Add Student
        </button>
      } />

      <div className="student-controls">
        <input className="student-search"
          placeholder="Search by name, register number or email"
          value={search}
          onChange={e => setSearch(e.target.value)}
        />

        <select className="student-filter"
          value={department}
          onChange={e => setDepartment(e.target.value)}>
          <option value="">All Departments</option>
          {DEPARTMENTS.map(d =>
            <option key={d.id} value={d.id}>{d.name}</option>
          )}
        </select>
      </div>

      <StudentTable
        students={filtered}
        onEdit={setSelected}
        onDelete={setDeleted}
        emptyTitle="No students found"
        emptyDetail="Try another search."
      />

      {selected !== undefined && (
        <StudentForm student={selected} onSave={save}
          onClose={() => setSelected(undefined)} />
      )}

      {deleted && (
        <Modal onClose={() => setDeleted(null)}>
          <h2>Delete {deleted.name}?</h2>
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

function StudentForm({ student, onSave, onClose }) {
  const [form, setForm] = useState({
    name: student?.name || "",
    registerNumber: student?.registerNumber || "",
    email: student?.email || "",
    departmentId: student ? String(student.departmentId) : "",
    cgpa: student ? String(student.cgpa) : ""
  });

  function update(e) {
    setForm({ ...form, [e.target.name]: e.target.value });
  }

  function submit(e) {
    e.preventDefault();

    const registerNumber = form.registerNumber.trim().toUpperCase();
    if (!form.name.trim() || !registerNumber ||
        !/^[A-Z0-9-]{1,30}$/.test(registerNumber) ||
        !form.email.trim() ||
        !form.departmentId || form.cgpa === "" ||
        !Number.isFinite(Number(form.cgpa)) ||
        Number(form.cgpa) < 0) {
      alert("Please enter valid student details.");
      return;
    }

    onSave({
      ...form,
      name: form.name.trim(),
      registerNumber,
      email: form.email.trim(),
      departmentId: Number(form.departmentId),
      cgpa: Number(form.cgpa)
    });
  }

  return (
    <Modal onClose={onClose}>
      <h2>{student ? "Edit Student" : "Add Student"}</h2>

      <form className="student-form" onSubmit={submit}>
        <Field label="Name">
          <input name="name" placeholder="Enter name"
            value={form.name} onChange={update} />
        </Field>

        <Field label="Register Number">
          <input name="registerNumber" placeholder="Enter register number"
            value={form.registerNumber} onChange={update} />
        </Field>

        <Field label="Email">
          <input name="email" type="email" placeholder="Enter email"
            value={form.email} onChange={update} />
        </Field>

        <Field label="Department">
          <select name="departmentId" value={form.departmentId}
            onChange={update}>
            <option value="">Select Department</option>
            {DEPARTMENTS.map(d =>
              <option key={d.id} value={d.id}>{d.name}</option>
            )}
          </select>
        </Field>

        <Field label="CGPA">
          <input name="cgpa" type="number" step="0.01"
            value={form.cgpa} onChange={update} />
        </Field>

        <div className="modal-actions">
          <button className="button button-primary" type="submit">
            Save Student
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
