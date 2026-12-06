import { useEffect, useRef, useState } from "react";
import { DEPARTMENTS } from "../data/students.js";
import { Field, PageHeading } from "./UIComponents.jsx";
import StudentTable from "./StudentTable.jsx";

export default function FindStudent({ students }) {
  const [searchType, setSearchType] = useState("partialName");
  const [query, setQuery] = useState("");
  const [departmentId, setDepartmentId] = useState("");
  const [results, setResults] = useState(null);
  const [error, setError] = useState("");
  const searchInputRef = useRef(null);

  useEffect(() => {
    // Focus the search box when this page first appears.
    searchInputRef.current?.focus();
  }, []);

  function searchStudents(event) {
    // Keep the search on this page and filter the sample list below.
    event.preventDefault();
    const searchValue = query.trim();
    if (!searchValue) {
      setError("Enter a value to search.");
      setResults(null);
      return;
    }
    if (searchType === "nameDepartment" && !departmentId) {
      setError("Choose a department for this search.");
      setResults(null);
      return;
    }

    const normalizedQuery = searchValue.toLowerCase();
    // Search the sample list locally; this page does not call the backend.
    const matchedStudents = students.filter((student) => {
      if (searchType === "exactName") return student.name.toLowerCase() === normalizedQuery;
      if (searchType === "email") return student.email.toLowerCase() === normalizedQuery;
      if (searchType === "id") return student.id === Number(searchValue);
      if (searchType === "nameDepartment") {
        return student.name.toLowerCase() === normalizedQuery
          && student.departmentId === Number(departmentId);
      }
      return student.name.toLowerCase().includes(normalizedQuery);
    });

    setError("");
    setResults(matchedStudents);
  }

  const needsDepartment = searchType === "nameDepartment";
  let inputLabel = "Name or value";
  let inputType = "search";
  let inputPlaceholder = "Enter a name";

  if (searchType === "id") {
    inputLabel = "Student ID";
    inputType = "number";
    inputPlaceholder = "e.g. 101";
  } else if (searchType === "email") {
    inputLabel = "Email address";
    inputPlaceholder = "name@example.com";
  }

  return (
    <>
      <PageHeading
        eyebrow="LOOKUP"
        title="Find a student"
        description="Try the lookup options supported by the student service."
      />
      <section className="panel search-panel">
        <div className="section-heading">
          <div>
            <h2>Search records</h2>
            <p>Search locally through the sample records; no request is sent.</p>
          </div>
          <span className="lookup-tag">Mock lookup</span>
        </div>
        <form className="lookup-form" onSubmit={searchStudents}>
          <Field label="Search method">
            <select value={searchType} onChange={(event) => {
              setSearchType(event.target.value);
              setError("");
              setResults(null);
            }}>
              <option value="partialName">Name contains</option>
              <option value="exactName">Exact name</option>
              <option value="email">Email address</option>
              <option value="id">Student ID</option>
              <option value="nameDepartment">Name and department</option>
            </select>
          </Field>
          <Field label={inputLabel}>
            <input
              ref={searchInputRef}
              type={inputType}
              min={searchType === "id" ? "1" : undefined}
              value={query}
              onChange={(event) => setQuery(event.target.value)}
              placeholder={inputPlaceholder}
            />
          </Field>
          {needsDepartment && (
            <Field label="Department">
              <select value={departmentId} onChange={(event) => setDepartmentId(event.target.value)}>
                <option value="">Select department</option>
                {DEPARTMENTS.map((department) => (
                  <option value={department.id} key={department.id}>{department.name}</option>
                ))}
              </select>
            </Field>
          )}
          <button className="button button-primary lookup-button" type="submit">Search records <span>→</span></button>
        </form>
        {error && <p className="field-error lookup-error" role="alert">{error}</p>}
      </section>

      {results !== null && (
        <section className="panel results-panel">
          <div className="section-heading">
            <div>
              <h2>Search results</h2>
              <p>{results.length} {results.length === 1 ? "student" : "students"} found</p>
            </div>
          </div>
          <StudentTable
            students={results}
            emptyTitle="No students found"
            emptyDetail="Try a different search value."
            showActions={false}
          />
        </section>
      )}
    </>
  );
}
