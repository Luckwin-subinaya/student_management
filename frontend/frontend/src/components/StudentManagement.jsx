import { useRef, useState } from "react";
import { DEPARTMENTS } from "../data/students.js";
import { Field, Modal, PageHeading } from "./UIComponents.jsx";
import StudentTable from "./StudentTable.jsx";

export default function StudentManagement({ students, setStudents, setNotice }) {
  const [searchText, setSearchText] = useState("");
  const [departmentFilter, setDepartmentFilter] = useState("");
  const [formStudent, setFormStudent] = useState(undefined);
  const [studentToDelete, setStudentToDelete] = useState(null);
  const searchRef = useRef(null);

  // Filter the in-memory list as the user types or chooses a department.
  const searchValue = searchText.trim().toLowerCase();
  const visibleStudents = students.filter((student) => {
    const matchesName = student.name.toLowerCase().includes(searchValue);
    const matchesEmail = student.email.toLowerCase().includes(searchValue);
    const matchesDepartment = !departmentFilter || student.departmentId === Number(departmentFilter);
    return (matchesName || matchesEmail) && matchesDepartment;
  });

  function saveStudent(data) {
    if (formStudent) {
      // Replace the edited student while keeping the other records unchanged.
      setStudents((current) => current.map((student) => (
        student.id === formStudent.id ? { ...student, ...data } : student
      )));
      setNotice("Student details updated in this demo.");
    } else {
      setStudents((current) => {
        let newId = 1;
        current.forEach((student) => {
          if (student.id >= newId) newId = student.id + 1;
        });
        return [...current, { id: newId, ...data }];
      });
      setNotice("Student added to this demo.");
    }
    setFormStudent(undefined);
  }

  function deleteStudent() {
    setStudents((current) => current.filter((student) => student.id !== studentToDelete.id));
    setNotice("Student removed from this demo.");
    setStudentToDelete(null);
  }

  return (
    <>
      <PageHeading
        eyebrow="RECORDS"
        title="Students"
        description="Manage the student records shown in this frontend demo."
        action={
          <button className="button button-primary" onClick={() => setFormStudent(null)}>
            <span>＋</span> Add student
          </button>
        }
      />

      <section className="panel">
        <div className="list-toolbar">
          <div>
            <h2>All students <span className="count-pill">{students.length}</span></h2>
            <p>Search by name or email, or filter by department.</p>
          </div>
          <div className="filter-controls">
            <label className="search-field">
              <span aria-hidden="true">⌕</span>
              <input
                ref={searchRef}
                type="search"
                placeholder="Search name or email"
                value={searchText}
                onChange={(event) => setSearchText(event.target.value)}
              />
            </label>
            <select
              aria-label="Filter by department"
              value={departmentFilter}
              onChange={(event) => setDepartmentFilter(event.target.value)}
            >
              <option value="">All departments</option>
              {DEPARTMENTS.map((department) => (
                <option key={department.id} value={department.id}>{department.name}</option>
              ))}
            </select>
            <button className="button button-quiet" onClick={() => searchRef.current?.focus()}>
              Focus search
            </button>
          </div>
        </div>

        <StudentTable
          students={visibleStudents}
          onEdit={setFormStudent}
          onDelete={setStudentToDelete}
          emptyTitle="No matching students"
          emptyDetail="Try another search or clear the department filter."
        />
      </section>

      {formStudent !== undefined && (
        <StudentFormModal
          student={formStudent}
          students={students}
          onClose={() => setFormStudent(undefined)}
          onSave={saveStudent}
        />
      )}

      {studentToDelete && (
        <ConfirmDeleteModal
          student={studentToDelete}
          onCancel={() => setStudentToDelete(null)}
          onConfirm={deleteStudent}
        />
      )}
    </>
  );
}

function StudentFormModal({ student, students, onClose, onSave }) {
  const [form, setForm] = useState(() => getStartingForm(student));
  const [errors, setErrors] = useState({});

  function updateField(event) {
    const { name, value } = event.target;
    // Controlled inputs copy each new value into React state.
    setForm((current) => ({ ...current, [name]: value }));
  }

  function submitForm(event) {
    // Keep the browser from reloading the page when the form is submitted.
    event.preventDefault();
    const nextErrors = {};
    const name = form.name.trim();
    const email = form.email.trim();
    const cgpa = Number(form.cgpa);

    if (name.length < 2 || name.length > 50) {
      nextErrors.name = "Enter a name between 2 and 50 characters.";
    }
    if (email.length > 100 || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      nextErrors.email = "Enter a valid email address (up to 100 characters).";
    }
    if (!form.departmentId || Number(form.departmentId) <= 0) {
      nextErrors.departmentId = "Choose a department.";
    }
    if (form.cgpa === "" || !Number.isFinite(cgpa) || cgpa < 0) {
      nextErrors.cgpa = "Enter a CGPA of 0 or higher.";
    }
    if (!student && students.some((item) => (
      item.name.toLowerCase() === name.toLowerCase()
      || item.email.toLowerCase() === email.toLowerCase()
    ))) {
      nextErrors.duplicate = "A student with this name or email is already in the demo list.";
    }

    setErrors(nextErrors);
    if (Object.keys(nextErrors).length) return;

    onSave({
      name,
      email,
      departmentId: Number(form.departmentId),
      cgpa,
    });
  }

  return (
    <Modal onClose={onClose} labelledBy="student-form-title">
      <div className="modal-heading">
        <div>
          <span className="eyebrow">{student ? `STUDENT #${student.id}` : "NEW RECORD"}</span>
          <h2 id="student-form-title">{student ? "Edit student" : "Add a student"}</h2>
        </div>
        <button className="icon-button" onClick={onClose} aria-label="Close form">×</button>
      </div>
      <p className="modal-intro">This form updates sample data only. It does not submit to the backend.</p>
      <form className="student-form" onSubmit={submitForm} noValidate>
        <Field label="Full name" error={errors.name}>
          <input name="name" value={form.name} onChange={updateField} placeholder="e.g. Alex Morgan" autoFocus />
        </Field>
        <Field label="Email address" error={errors.email}>
          <input name="email" type="email" value={form.email} onChange={updateField} placeholder="alex@example.com" />
        </Field>
        <div className="form-grid">
          <Field label="Department" error={errors.departmentId}>
            <select name="departmentId" value={form.departmentId} onChange={updateField}>
              <option value="">Select department</option>
              {DEPARTMENTS.map((department) => (
                <option value={department.id} key={department.id}>{department.name}</option>
              ))}
            </select>
          </Field>
          <Field label="CGPA" error={errors.cgpa}>
            <input name="cgpa" type="number" min="0" step="0.01" value={form.cgpa} onChange={updateField} placeholder="e.g. 8.25" />
          </Field>
        </div>
        {errors.duplicate && <p className="field-error form-error">{errors.duplicate}</p>}
        <div className="modal-actions">
          <button className="button button-secondary" type="button" onClick={onClose}>Cancel</button>
          <button className="button button-primary" type="submit">{student ? "Save changes" : "Add student"}</button>
        </div>
      </form>
    </Modal>
  );
}

function getStartingForm(student) {
  if (student) {
    return {
      name: student.name,
      email: student.email,
      departmentId: String(student.departmentId),
      cgpa: String(student.cgpa),
    };
  }

  return { name: "", email: "", departmentId: "", cgpa: "" };
}

function ConfirmDeleteModal({ student, onCancel, onConfirm }) {
  return (
    <Modal onClose={onCancel} labelledBy="delete-title">
      <div className="modal-heading">
        <div>
          <span className="eyebrow">CONFIRM ACTION</span>
          <h2 id="delete-title">Remove this student?</h2>
        </div>
        <button className="icon-button" onClick={onCancel} aria-label="Close confirmation">×</button>
      </div>
      <p className="modal-intro">
        <strong>{student.name}</strong> (ID {student.id}) will be removed from this demo list.
      </p>
      <div className="modal-actions">
        <button className="button button-secondary" onClick={onCancel}>Cancel</button>
        <button className="button button-danger" onClick={onConfirm}>Remove student</button>
      </div>
    </Modal>
  );
}
