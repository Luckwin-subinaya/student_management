import { useCallback, useEffect, useState } from "react";
import { apiRequest } from "../api";
import { Field, PageHeading } from "./UIComponents.jsx";

const EMPTY_COURSE = {
  code: "",
  name: "",
  totalSeats: "",
  allocations: [{ departmentId: "", percentage: "100" }],
};

export default function AdminCourseManagement() {
  const [departments, setDepartments] = useState([]);
  const [courses, setCourses] = useState([]);
  const [course, setCourse] = useState(EMPTY_COURSE);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [courseSearch, setCourseSearch] = useState("");

  const refresh = useCallback(async () => {
    setLoading(true);
    setError("");
    try {
      const [departmentResults, courseResults] = await Promise.all([
        apiRequest("/admin/departments"),
        apiRequest("/admin/courses"),
      ]);
      setDepartments(departmentResults);
      setCourses(courseResults);
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    let active = true;
    Promise.all([
      apiRequest("/admin/departments"),
      apiRequest("/admin/courses"),
    ])
      .then(([departmentResults, courseResults]) => {
        if (active) {
          setDepartments(departmentResults);
          setCourses(courseResults);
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

  function updateAllocation(index, field, value) {
    setCourse((current) => ({
      ...current,
      allocations: current.allocations.map((allocation, allocationIndex) =>
        allocationIndex === index
          ? { ...allocation, [field]: value }
          : allocation
      ),
    }));
  }

  function addAllocation() {
    const usedDepartmentIds = course.allocations.map(
      (allocation) => Number(allocation.departmentId)
    );
    const nextDepartment = departments.find(
      (department) => !usedDepartmentIds.includes(department.id)
    );
    setCourse((current) => ({
      ...current,
      allocations: [
        ...current.allocations,
        {
          departmentId: nextDepartment ? String(nextDepartment.id) : "",
          percentage: "",
        },
      ],
    }));
  }

  function removeAllocation(index) {
    setCourse((current) => ({
      ...current,
      allocations: current.allocations.filter(
        (_, allocationIndex) => allocationIndex !== index
      ),
    }));
  }

  async function createCourse(event) {
    event.preventDefault();
    setError("");
    setNotice("");

    const allocations = course.allocations.map((allocation) => ({
      departmentId: Number(allocation.departmentId),
      percentage: Number(allocation.percentage),
    }));
    const totalPercentage = allocations.reduce(
      (total, allocation) => total + allocation.percentage,
      0
    );
    const departmentIds = allocations.map((allocation) => allocation.departmentId);

    if (
      allocations.length === 0 ||
      allocations.some((allocation) =>
        !Number.isInteger(allocation.departmentId) ||
        allocation.departmentId < 1 ||
        !Number.isInteger(allocation.percentage) ||
        allocation.percentage < 1 ||
        allocation.percentage > 100
      ) ||
      new Set(departmentIds).size !== departmentIds.length ||
      totalPercentage !== 100
    ) {
      setError("Choose each department once and make the allocation percentages total 100%.");
      return;
    }

    setSaving(true);
    try {
      await apiRequest("/admin/courses", {
        method: "POST",
        body: JSON.stringify({
          code: course.code.trim(),
          name: course.name.trim(),
          totalSeats: Number(course.totalSeats),
          allocations,
        }),
      });
      setNotice(`Course ${course.code.trim().toUpperCase()} created.`);
      await refresh();
      setCourse({
        ...EMPTY_COURSE,
        allocations: [{
          departmentId: departments.length ? String(departments[0].id) : "",
          percentage: "100",
        }],
      });
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setSaving(false);
    }
  }

  const allocatedPercentage = course.allocations.reduce(
    (total, allocation) => total + (Number(allocation.percentage) || 0),
    0
  );
  const coursesByDepartment = new Map(
    departments.map((department) => [department.id, []])
  );
  courses.forEach((item) => {
    if (!coursesByDepartment.has(item.departmentId)) {
      coursesByDepartment.set(item.departmentId, []);
    }
    coursesByDepartment.get(item.departmentId).push(item);
  });
  const normalizedSearch = courseSearch.trim().toLowerCase();
  const visibleDepartments = departments
    .map((department) => ({
      ...department,
      courses: (coursesByDepartment.get(department.id) || []).filter((item) =>
        `${item.courseCode} ${item.courseName}`.toLowerCase().includes(normalizedSearch)
      ),
    }))
    .filter((department) => !normalizedSearch || department.courses.length > 0);
  const uniqueCourseCount = new Set(courses.map((item) => item.courseId)).size;
  const allocatedSeats = courses.reduce(
    (total, item) => total + item.departmentSeatLimit,
    0
  );
  const enrolledSeats = courses.reduce(
    (total, item) => total + item.departmentEnrolled,
    0
  );

  return (
    <>
      <PageHeading
        title="Course management"
        description="Create courses and divide their seats between departments."
        action={
          <button
            className="button button-secondary"
            type="button"
            onClick={refresh}
            disabled={loading}
          >
            {loading ? "Loading…" : "Refresh"}
          </button>
        }
      />

      {notice && <p className="demo-message" role="status">{notice}</p>}
      {error && <p className="field-error" role="alert">{error}</p>}

      <form className="student-form panel account-card course-admin-form" onSubmit={createCourse}>
        <div className="course-admin-title">
          <span className="course-admin-icon" aria-hidden="true">+</span>
          <div>
            <span className="course-section-kicker">COURSE SETUP</span>
            <h2>Create a course</h2>
            <p className="course-admin-help">
              Set the course details, then divide its seats across departments.
            </p>
          </div>
        </div>

        <div className="course-admin-fields">
          <Field label="Course code">
            <input
              maxLength="30"
              required
              value={course.code}
              onChange={(event) => setCourse({ ...course, code: event.target.value })}
              placeholder="e.g. CS101"
            />
          </Field>
          <Field label="Course name">
            <input
              maxLength="120"
              required
              value={course.name}
              onChange={(event) => setCourse({ ...course, name: event.target.value })}
              placeholder="e.g. Introduction to Computing"
            />
          </Field>
          <Field label="Total seats">
            <input
              type="number"
              min="1"
              step="1"
              required
              value={course.totalSeats}
              onChange={(event) => setCourse({ ...course, totalSeats: event.target.value })}
            />
          </Field>
        </div>

        <div className="course-allocation-heading">
          <div>
            <h3>Department seat allocation</h3>
            <p>Allocation percentages must add up to 100%.</p>
          </div>
          <span className={allocatedPercentage === 100 ? "allocation-total valid" : "allocation-total"}>
            {allocatedPercentage}%
          </span>
        </div>

        {course.allocations.map((allocation, index) => (
          <div className="course-allocation-row" key={index}>
            <Field label="Department">
              <select
                required
                value={allocation.departmentId}
                onChange={(event) => updateAllocation(index, "departmentId", event.target.value)}
              >
                <option value="">Select a department</option>
                {departments.map((department) => {
                  const usedElsewhere = course.allocations.some(
                    (item, itemIndex) =>
                      itemIndex !== index &&
                      Number(item.departmentId) === department.id
                  );
                  return (
                    <option key={department.id} value={department.id} disabled={usedElsewhere}>
                      {department.name}
                    </option>
                  );
                })}
              </select>
            </Field>
            <Field label="Share (%)">
              <input
                type="number"
                min="1"
                max="100"
                step="1"
                required
                value={allocation.percentage}
                onChange={(event) => updateAllocation(index, "percentage", event.target.value)}
              />
            </Field>
            {course.allocations.length > 1 && (
              <button
                className="button button-secondary allocation-remove"
                type="button"
                onClick={() => removeAllocation(index)}
              >
                Remove
              </button>
            )}
          </div>
        ))}

        <div className="course-admin-actions">
          <button
            className="button button-secondary"
            type="button"
            onClick={addAllocation}
            disabled={departments.length <= course.allocations.length}
          >
            + Add department
          </button>
          <button
            className="button button-primary"
            type="submit"
            disabled={loading || saving || departments.length === 0}
          >
            {saving ? "Creating…" : "Create course"}
          </button>
        </div>

        {!loading && departments.length === 0 && (
          <p className="field-error">
            Create a department before adding a course.
          </p>
        )}
      </form>

      <section className="course-overview">
        <div className="course-overview-heading">
          <div>
            <span className="course-section-kicker">ACADEMIC CATALOG</span>
            <h2>Courses by department</h2>
            <p>Review seat allocation and enrollment across your departments.</p>
          </div>
          <label className="course-search">
            <span aria-hidden="true">⌕</span>
            <input
              type="search"
              value={courseSearch}
              onChange={(event) => setCourseSearch(event.target.value)}
              placeholder="Search courses"
              aria-label="Search courses by name or code"
            />
          </label>
        </div>
        <div className="course-summary-grid">
          <div className="course-summary-card">
            <span className="course-summary-icon course-summary-icon-purple" aria-hidden="true">▤</span>
            <div><small>Courses</small><strong>{uniqueCourseCount}</strong></div>
          </div>
          <div className="course-summary-card">
            <span className="course-summary-icon course-summary-icon-blue" aria-hidden="true">⌂</span>
            <div><small>Departments</small><strong>{departments.length}</strong></div>
          </div>
          <div className="course-summary-card">
            <span className="course-summary-icon course-summary-icon-green" aria-hidden="true">◫</span>
            <div><small>Allocated seats</small><strong>{allocatedSeats}</strong></div>
          </div>
          <div className="course-summary-card">
            <span className="course-summary-icon course-summary-icon-amber" aria-hidden="true">✓</span>
            <div><small>Seats enrolled</small><strong>{enrolledSeats}</strong></div>
          </div>
        </div>
        {loading ? (
          <div className="course-empty-state">
            <span className="course-loading-mark" aria-hidden="true" />
            <strong>Loading course overview</strong>
            <p>Fetching course allocations and department details.</p>
          </div>
        ) : departments.length === 0 ? (
          <div className="course-empty-state">
            <span className="course-empty-icon" aria-hidden="true">⌂</span>
            <strong>No departments yet</strong>
            <p>Create a department before allocating courses.</p>
          </div>
        ) : visibleDepartments.length === 0 ? (
          <div className="course-empty-state">
            <span className="course-empty-icon" aria-hidden="true">⌕</span>
            <strong>No matching courses</strong>
            <p>Try another course name or course code.</p>
          </div>
        ) : (
          <div className="department-course-list">
            {visibleDepartments.map((department) => {
              const departmentCourses = department.courses;
              return (
                <section className="department-course-card" key={department.id}>
                  <header className="department-course-header">
                    <span className="department-course-mark" aria-hidden="true">
                      {department.name.slice(0, 1).toUpperCase()}
                    </span>
                    <div className="department-course-heading">
                      <h3>{department.name}</h3>
                      <p>{departmentCourses.length} {departmentCourses.length === 1 ? "course" : "courses"}</p>
                    </div>
                    <span className="department-course-count">
                      {departmentCourses.length} allocated
                    </span>
                  </header>
                  {departmentCourses.length ? (
                    <div className="department-course-items">
                      {departmentCourses.map((item) => {
                        const seatsUsedPercent = item.departmentSeatLimit
                          ? Math.min(100, Math.round(
                              item.departmentEnrolled / item.departmentSeatLimit * 100
                            ))
                          : 0;
                        return (
                          <article className="department-course-item" key={`${department.id}-${item.courseId}`}>
                            <div className="department-course-identity">
                              <span className="course-code-badge">{item.courseCode}</span>
                              <div>
                                <h4>{item.courseName}</h4>
                                <p>{item.totalSeats} total course seats</p>
                              </div>
                            </div>
                            <div className="course-allocation-stat">
                              <div className="course-stat-label">
                                <span>Department allocation</span>
                                <strong>{item.allocationPercent}%</strong>
                              </div>
                              <div className="course-allocation-track" aria-hidden="true">
                                <span style={{ width: `${item.allocationPercent}%` }} />
                              </div>
                              <small>{item.departmentSeatLimit} seats reserved</small>
                            </div>
                            <div className="course-enrollment-stat">
                              <div className="course-stat-label">
                                <span>Enrolled</span>
                                <strong>{item.departmentEnrolled} / {item.departmentSeatLimit}</strong>
                              </div>
                              <div
                                className="course-enrollment-track"
                                role="progressbar"
                                aria-label={`${item.courseName} seats enrolled in ${department.name}`}
                                aria-valuemin="0"
                                aria-valuemax={item.departmentSeatLimit}
                                aria-valuenow={Math.min(item.departmentEnrolled, item.departmentSeatLimit)}
                              >
                                <span style={{ width: `${seatsUsedPercent}%` }} />
                              </div>
                              <small>{Math.max(0, item.departmentSeatLimit - item.departmentEnrolled)} seats available</small>
                            </div>
                            <span className={`course-status ${item.active ? "is-active" : "is-inactive"}`}>
                              <span aria-hidden="true" />
                              {item.active ? "Active" : "Inactive"}
                            </span>
                          </article>
                        );
                      })}
                    </div>
                  ) : (
                    <p className="department-course-empty">No courses allocated to this department.</p>
                  )}
                </section>
              );
            })}
          </div>
        )}
      </section>
    </>
  );
}
