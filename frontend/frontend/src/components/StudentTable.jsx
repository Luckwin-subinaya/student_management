import { Link } from "react-router-dom";
import { EmptyState, StudentAvatar } from "./UIComponents.jsx";

export default function StudentTable({
  students,
  onEdit,
  onDelete,
  emptyTitle,
  emptyDetail,
  showActions = true,
}) {
  if (!students.length) {
    return <EmptyState title={emptyTitle} detail={emptyDetail} />;
  }

  return (
    <div className="table-scroll">
      <table className="student-table">
        <thead>
          <tr>
            <th>Student</th>
            <th>Register number</th>
            <th>Department</th>
            <th>CGPA</th>
            {showActions && <th className="actions-heading">Actions</th>}
          </tr>
        </thead>
        <tbody>
          {students.map((student) => (
            <tr key={student.id}>
              <td data-label="Student">
                <div className="student-cell">
                  <StudentAvatar name={student.name} />
                  <span>
                    <Link className="student-name" to={`/students/${student.id}`}>{student.name}</Link>
                    <small>{student.email}</small>
                  </span>
                </div>
              </td>
              <td data-label="Register number">{student.registerNumber || "—"}</td>
              <td data-label="Department">{student.department || "—"}</td>
              <td data-label="CGPA">
                <span className="cgpa-pill">
                  {Number.isFinite(Number(student.cgpa)) ? Number(student.cgpa).toFixed(2) : "—"}
                </span>
              </td>
              {showActions && (
                <td data-label="Actions" className="table-actions">
                  <button className="small-action" onClick={() => onEdit(student)}>Edit</button>
                  <button className="small-action delete-action" onClick={() => onDelete(student)}>Delete</button>
                </td>
              )}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
