
import { useState } from "react";
import { Link } from "react-router-dom";
import { Field, PageHeading } from "./UIComponents.jsx";

export default function Register() {
  const [form, setForm] = useState({ username: "", password: "" });
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  function submitRegistration(event) {
    event.preventDefault();
    setMessage("");
    setError("");

    const username = form.username.trim();

    if (username.length < 3 || username.length > 80) {
      setError("Username must be between 3 and 80 characters.");
      return;
    }

    if (form.password.length < 12 || form.password.length > 64) {
      setError("Password must be between 12 and 64 characters.");
      return;
    }

    // Save registered credentials for this demo
    sessionStorage.setItem("username", username);
    sessionStorage.setItem("password", form.password);

    setMessage("Registration successful! You can now login.");
    setForm({ username: "", password: "" });
  }

  return (
    <>
      <PageHeading title="Register" description="Create your account." />

      <section className="account-layout">
        <div className="panel account-card">
          <form className="student-form" onSubmit={submitRegistration}>
            <h2>Create an account</h2>

            <Field label="Username">
              <input
                value={form.username}
                onChange={(e) =>
                  setForm({ ...form, username: e.target.value })
                }
                placeholder="Enter username"
              />
            </Field>

            <Field label="Password">
              <input
                type="password"
                value={form.password}
                onChange={(e) =>
                  setForm({ ...form, password: e.target.value })
                }
                placeholder="Enter password"
              />
            </Field>

            {error && <p className="field-error">{error}</p>}
            {message && <p className="demo-message">{message}</p>}

            <button className="button button-primary" type="submit">
              Register
            </button>

            <p>
              Already registered? <Link to="/login">Login here</Link>
            </p>
          </form>
        </div>
      </section>
    </>
  );
}
