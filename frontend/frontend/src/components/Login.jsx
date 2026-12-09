
import { useState } from "react";
import { Link } from "react-router-dom";
import { Field, PageHeading } from "./UIComponents.jsx";

export default function Login() {
  const [form, setForm] = useState({ username: "", password: "" });
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  function submitLogin(event) {
    event.preventDefault();
    setMessage("");
    setError("");

    const username = form.username.trim();

    if (!username || !form.password) {
      setError("Please enter username and password.");
      return;
    }

    // Get registered credentials
    const savedUsername = sessionStorage.getItem("username");
    const savedPassword = sessionStorage.getItem("password");

    // Check login credentials
    if (username === savedUsername && form.password === savedPassword) {
      setMessage("Login successful!");
      setForm({ username: "", password: "" });
    } else {
      setError("Invalid username or password.");
    }
  }

  return (
    <>
      <PageHeading title="Login" description="Welcome back." />

      <section className="account-layout">
        <div className="panel account-card">
          <form className="student-form" onSubmit={submitLogin}>
            <h2>Welcome back</h2>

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
              Login
            </button>

            <p>
              Need an account? <Link to="/register">Register here</Link>
            </p>
          </form>
        </div>
      </section>
    </>
  );
}


