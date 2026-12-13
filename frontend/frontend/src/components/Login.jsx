import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { apiRequest } from "../api";
import { Field, PageHeading } from "./UIComponents.jsx";

export default function Login({ onLogin }) {
  const [form, setForm] = useState({ username: "", password: "" });
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  async function submitLogin(event) {
    event.preventDefault();
    setError("");
    const username = form.username.trim();

    if (!username || !form.password) {
      setError("Please enter username and password.");
      return;
    }

    setLoading(true);
    try {
      const result = await apiRequest("/auth/login", {
        method: "POST",
        body: JSON.stringify({ username, password: form.password }),
      });
      const destination = onLogin(result.accessToken);
      setForm({ username: "", password: "" });
      navigate(destination, { replace: true });
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <>
      <PageHeading title="Sign in" description="Use your assigned account to continue." />

      <section className="account-layout">
        <div className="panel account-card">
          <form className="student-form" onSubmit={submitLogin}>
            <h2>Welcome back</h2>

            <Field label="Username">
              <input
                type="text"
                autoComplete="username"
                required
                value={form.username}
                onChange={(event) =>
                  setForm({ ...form, username: event.target.value })
                }
                placeholder="Enter username"
              />
            </Field>

            <Field label="Password">
              <input
                type="password"
                autoComplete="current-password"
                required
                value={form.password}
                onChange={(e) =>
                  setForm({ ...form, password: e.target.value })
                }
                placeholder="Enter password"
              />
            </Field>

            {error && <p className="field-error">{error}</p>}

            <button className="button button-primary" type="submit" disabled={loading}>
              {loading ? "Signing in…" : "Sign in"}
            </button>

          </form>
        </div>
      </section>
    </>
  );
}


