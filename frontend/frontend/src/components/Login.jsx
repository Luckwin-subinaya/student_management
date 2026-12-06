import { useState } from "react";
import { Link } from "react-router-dom";
import { Field, PageHeading } from "./UIComponents.jsx";

export default function Login() {
  const [form, setForm] = useState({ username: "", password: "" });
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  function submitLogin(event) {
    // Validate for the demo only; do not send or save credentials.
    event.preventDefault();
    setMessage("");
    const username = form.username.trim();

    if (!username) {
      setError("Username is required.");
      return;
    }
    if (username.length > 80) {
      setError("Username must be 80 characters or fewer.");
      return;
    }
    if (!form.password) {
      setError("Password is required.");
      return;
    }
    if (form.password.length > 72) {
      setError("Password is too long.");
      return;
    }

    setError("");
    setMessage("Demo only: login was not sent to a server. Your password has been cleared.");
    setForm({ username: "", password: "" });
  }

  return (
    <>
      <PageHeading
        eyebrow="ACCOUNT"
        title="Login"
        description="A frontend-only preview of your backend login form."
      />
      <section className="account-layout">
        <div className="panel account-card">
          <form className="student-form" onSubmit={submitLogin} noValidate>
            <h2>Welcome back</h2>
            <p className="account-description">Enter your username and password to preview the login form.</p>
            <Field label="Username">
              <input
                autoComplete="username"
                maxLength={80}
                value={form.username}
                onChange={(event) => setForm((current) => ({ ...current, username: event.target.value }))}
                placeholder="Your username"
              />
            </Field>
            <Field label="Password">
              <input
                type="password"
                autoComplete="current-password"
                maxLength={72}
                value={form.password}
                onChange={(event) => setForm((current) => ({ ...current, password: event.target.value }))}
                placeholder="Your password"
              />
            </Field>
            {error && <p className="field-error" role="alert">{error}</p>}
            {message && <p className="demo-message" role="status">{message}</p>}
            <button className="button button-primary account-submit" type="submit">Preview login</button>
            <p className="security-note">
              Need an account? <Link className="text-link" to="/register">Register here</Link>
            </p>
          </form>
        </div>
        <aside className="account-info">
          <span className="info-mark">i</span>
          <h2>Not connected</h2>
          <p>
            This page only demonstrates the login form. It does not authenticate you or contact the backend.
            Credentials are not saved.
          </p>
        </aside>
      </section>
    </>
  );
}
