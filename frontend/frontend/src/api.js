const API_BASE_URL = import.meta.env.VITE_API_URL || "";
const ACCESS_TOKEN_KEY = "accessToken";

export function getAccessToken() {
  return localStorage.getItem(ACCESS_TOKEN_KEY);
}

export function setAccessToken(token) {
  localStorage.setItem(ACCESS_TOKEN_KEY, token);
}

export function clearAccessToken() {
  localStorage.removeItem(ACCESS_TOKEN_KEY);
}

export function hasRole(token, role) {
  if (!token) return false;

  try {
    const encodedPayload = token.split(".")[1]
      .replace(/-/g, "+")
      .replace(/_/g, "/");
    const payload = JSON.parse(atob(encodedPayload));
    return payload.roles?.includes(`ROLE_${role}`) ?? false;
  } catch {
    return false;
  }
}

export function getTokenSubject(token) {
  if (!token) return "";

  try {
    const encodedPayload = token.split(".")[1]
      .replace(/-/g, "+")
      .replace(/_/g, "/");
    const payload = JSON.parse(atob(encodedPayload));
    return typeof payload.sub === "string" ? payload.sub : "";
  } catch {
    return "";
  }
}

export async function apiRequest(path, options = {}) {
  const headers = new Headers(options.headers || {});
  const token = getAccessToken();
  const publicAuthEndpoint = [
    "/auth/login",
    "/auth/register",
    "/auth/refresh",
  ].includes(path);

  if (token && !publicAuthEndpoint) {
    headers.set("Authorization", `Bearer ${token}`);
  }
  if (typeof options.body === "string" && !headers.has("Content-Type")) {
    headers.set("Content-Type", "application/json");
  }

  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    headers,
  });
  const responseText = await response.text();
  let body = null;

  if (responseText) {
    try {
      body = JSON.parse(responseText);
    } catch {
      body = null;
    }
  }

  if (!response.ok) {
    if (response.status === 401 && token && !publicAuthEndpoint) {
      clearAccessToken();
      window.dispatchEvent(new Event("auth-expired"));
    }
    throw new Error(
      body?.detail || body?.message || body?.title || responseText ||
      `Request failed (${response.status})`
    );
  }

  return body;
}
