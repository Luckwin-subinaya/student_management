import { useState } from "react";
import { Link } from "react-router-dom";
import { Field, PageHeading } from "./UIComponents.jsx";

export default function Register() {
  const [form, setForm] = useState({ username: "", password: "" });
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  function submitRegistration(event) {
    // Validate for the demo only; do not send or save credentials.
    event.preventDefault();
    setMessage("");
    const username = form.username.trim();

    if (username.length < 3 || username.length > 80) {
      setError("Username must be between 3 and 80 characters.");
      return;
    }
    if (form.password.length < 12 || form.password.length > 64) {
      setError("Password must be between 12 and 64 characters.");
      return;
    }

    setError("");
    setMessage("Demo only: registration was not sent to a server. Your password has been cleared.");
    setForm({ username: "", password: "" });
  }

  return (
    <>
      <PageHeading
        eyebrow="ACCOUNT"
        title="Register"
        description="A frontend-only preview of your backend registration form."
      />
      <section className="account-layout">
        <div className="panel account-card">
          <form className="student-form" onSubmit={submitRegistration} noValidate>
            <h2>Create an account</h2>
            <p className="account-description">Choose a username and password to preview registration.</p>
            <Field label="Username">
              <input
                autoComplete="username"
                maxLength={80}
                value={form.username}
                onChange={(event) => setForm((current) => ({ ...current, username: event.target.value }))}
                placeholder="3 to 80 characters"
              />
            </Field>
            <Field label="Password">
              <input
                type="password"
                autoComplete="new-password"
                maxLength={64}
                value={form.password}
                onChange={(event) => setForm((current) => ({ ...current, password: event.target.value }))}
                placeholder="12 to 64 characters"
              />
            </Field>
            {error && <p className="field-error" role="alert">{error}</p>}
            {message && <p className="demo-message" role="status">{message}</p>}
            <button className="button button-primary account-submit" type="submit">Preview registration</button>
            <p className="security-note">
              Already registered? <Link className="text-link" to="/login">Go to login</Link>
            </p>
          </form>
        </div>
        <aside className="account-info">
          <span className="info-mark">i</span>
          <h2>Not connected</h2>
          <p>
            This page only demonstrates registration. It does not create an account or contact the backend.
            Credentials are not saved.
          </p>
        </aside>
      </section>
    </>
  );
}
