import { useCallback, useEffect, useState } from "react";
import { apiRequest } from "../api";
import { Field, PageHeading } from "./UIComponents.jsx";

const EMPTY_ADMIN_FORM = { email: "", password: "", departmentId: "" };

export default function DepartmentAdminManagement() {
  const [admins, setAdmins] = useState([]);
  const [departments, setDepartments] = useState([]);
  const [departmentForm, setDepartmentForm] = useState({ name: "" });
  const [adminForm, setAdminForm] = useState(EMPTY_ADMIN_FORM);
  const [loading, setLoading] = useState(true);
  const [savingDepartment, setSavingDepartment] = useState(false);
  const [savingAdmin, setSavingAdmin] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  const refresh = useCallback(async () => {
    setLoading(true);
    setError("");
    try {
      const [adminResults, departmentResults] = await Promise.all([
        apiRequest("/admin/department-admins"),
        apiRequest("/admin/departments"),
      ]);
      setAdmins(adminResults);
      setDepartments(departmentResults);
      return true;
    } catch (requestError) {
      setError(requestError.message);
      return false;
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    let active = true;
    Promise.all([
      apiRequest("/admin/department-admins"),
      apiRequest("/admin/departments"),
    ])
      .then(([adminResults, departmentResults]) => {
        if (active) {
          setAdmins(adminResults);
          setDepartments(departmentResults);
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

  async function createDepartment(event) {
    event.preventDefault();
    setSavingDepartment(true);
    setError("");
    setNotice("");

    try {
      const created = await apiRequest("/admin/departments", {
        method: "POST",
        body: JSON.stringify({ name: departmentForm.name.trim() }),
      });
      setDepartmentForm({ name: "" });
      setAdminForm((current) => ({
        ...current,
        departmentId: String(created.id),
      }));
      setNotice(`${created.name} created. You can now assign a department admin.`);
      await refresh();
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setSavingDepartment(false);
    }
  }

  async function createAdmin(event) {
    event.preventDefault();
    setSavingAdmin(true);
    setError("");
    setNotice("");

    try {
      await apiRequest("/admin/department-admins", {
        method: "POST",
        body: JSON.stringify({
          email: adminForm.email.trim().toLowerCase(),
          password: adminForm.password,
          departmentId: Number(adminForm.departmentId),
        }),
      });
      setAdminForm(EMPTY_ADMIN_FORM);
      setNotice("Department admin created.");
      await refresh();
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setSavingAdmin(false);
    }
  }

  return (
    <>
      <PageHeading
        title="Superadmin setup"
        description="Create a department first, then assign a department admin to it."
        action={
          <button className="button button-secondary" onClick={refresh} disabled={loading}>
            {loading ? "Loading…" : "Refresh"}
          </button>
        }
      />

      {notice && <p className="demo-message" role="status">{notice}</p>}
      {error && <p className="field-error" role="alert">{error}</p>}

      <div className="superadmin-forms">
        <form className="student-form panel account-card" onSubmit={createDepartment}>
          <span className="setup-step">STEP 1</span>
          <h2>Create a department</h2>
          <Field label="Department name">
            <input
              minLength="2"
              maxLength="80"
              required
              value={departmentForm.name}
              onChange={(event) => setDepartmentForm({ name: event.target.value })}
              placeholder="e.g. Computer Science"
            />
          </Field>
          <button
            className="button button-primary"
            type="submit"
            disabled={savingDepartment || loading}
          >
            {savingDepartment ? "Creating…" : "Create department"}
          </button>
        </form>

        <form className="student-form panel account-card" onSubmit={createAdmin}>
          <span className="setup-step">STEP 2</span>
          <h2>Add its department admin</h2>
          <Field label="Email">
            <input
              type="email"
              autoComplete="email"
              maxLength="100"
              required
              value={adminForm.email}
              onChange={(event) =>
                setAdminForm({ ...adminForm, email: event.target.value })
              }
              placeholder="admin@example.edu"
            />
          </Field>
          <Field label="Password">
            <input
              type="password"
              autoComplete="new-password"
              minLength="12"
              maxLength="64"
              pattern="(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9\s]).{12,64}"
              title="Use 12–64 characters, including an uppercase letter, a number, and a special symbol."
              required
              value={adminForm.password}
              onChange={(event) =>
                setAdminForm({ ...adminForm, password: event.target.value })
              }
              placeholder="12+ characters, with uppercase, number, and symbol"
            />
          </Field>
          <Field label="Department">
            <select
              required
              value={adminForm.departmentId}
              onChange={(event) => setAdminForm({ ...adminForm, departmentId: event.target.value })}
            >
              <option value="">Select a department</option>
              {departments.map((department) => (
                <option key={department.id} value={department.id}>
                  {department.name}
                </option>
              ))}
            </select>
          </Field>
          {!loading && departments.length === 0 && (
            <p className="field-error">Create a department before assigning its admin.</p>
          )}
          <button
            className="button button-primary"
            type="submit"
            disabled={savingAdmin || loading || departments.length === 0}
          >
            {savingAdmin ? "Creating…" : "Create department admin"}
          </button>
        </form>
      </div>

      <div className="superadmin-lists">
        <section className="panel results-panel">
          <div className="section-heading">
            <div>
              <h2>Departments</h2>
              <p>Departments available for admin assignment.</p>
            </div>
          </div>
          {loading ? (
            <p className="page-state">Loading departments…</p>
          ) : departments.length ? (
            <div className="table-scroll">
              <table className="student-table">
                <thead><tr><th>ID</th><th>Department</th></tr></thead>
                <tbody>
                  {departments.map((department) => (
                    <tr key={department.id}>
                      <td>{department.id}</td>
                      <td>{department.name}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          ) : (
            <p className="page-state">No departments have been created yet.</p>
          )}
        </section>

        <section className="panel results-panel">
          <div className="section-heading">
            <div>
              <h2>Department admins</h2>
              <p>Admin accounts and their assigned departments.</p>
            </div>
          </div>
          {loading ? (
            <p className="page-state">Loading department admins…</p>
          ) : admins.length ? (
            <div className="table-scroll">
              <table className="student-table">
                <thead>
                  <tr><th>Email</th><th>Department</th></tr>
                </thead>
                <tbody>
                  {admins.map((admin) => (
                    <tr key={admin.id}>
                      <td>{admin.email}</td>
                      <td>{admin.departmentName}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          ) : (
            <p className="page-state">No department admins have been created yet.</p>
          )}
        </section>
      </div>
    </>
  );
}
