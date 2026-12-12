import { useEffect, useState } from "react";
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
  const [course, setCourse] = useState(EMPTY_COURSE);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  useEffect(() => {
    let active = true;
    apiRequest("/admin/departments")
      .then((result) => {
        if (active) setDepartments(result);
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

  return (
    <>
      <PageHeading
        title="Course management"
        description="Create courses and divide their seats between departments."
      />

      {notice && <p className="demo-message" role="status">{notice}</p>}
      {error && <p className="field-error" role="alert">{error}</p>}

      <form className="student-form panel account-card course-admin-form" onSubmit={createCourse}>
        <h2>Create a course</h2>
        <p className="course-admin-help">
          Students can enroll in the course only when seats are allocated to their department.
        </p>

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
    </>
  );
}
