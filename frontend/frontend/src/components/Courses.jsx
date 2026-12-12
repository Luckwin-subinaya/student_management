import { useCallback, useEffect, useState } from "react";
import { apiRequest } from "../api";
import { PageHeading } from "./UIComponents.jsx";

export default function Courses() {
  const [courses, setCourses] = useState([]);
  const [enrolledCourseIds, setEnrolledCourseIds] = useState([]);
  const [loading, setLoading] = useState(true);
  const [enrollingId, setEnrollingId] = useState(null);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  const loadCourses = useCallback(async () => {
    const result = await apiRequest("/courses");
    setCourses(result);
    return result;
  }, []);

  useEffect(() => {
    let active = true;
    apiRequest("/courses")
      .then((result) => {
        if (active) setCourses(result);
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

  async function refresh() {
    setLoading(true);
    setError("");
    try {
      await loadCourses();
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setLoading(false);
    }
  }

  async function enroll(course) {
    setEnrollingId(course.courseId);
    setError("");
    setNotice("");

    try {
      const result = await apiRequest(`/courses/${course.courseId}/enroll`, {
        method: "POST",
      });
      setEnrolledCourseIds((current) =>
        current.includes(course.courseId)
          ? current
          : [...current, course.courseId]
      );
      setCourses((current) => current.map((item) =>
        item.courseId === result.courseId
          ? {
              ...item,
              departmentEnrolled: result.departmentEnrolled,
              availableSeats: result.availableSeats,
            }
          : item
      ));
      setNotice(`Enrolled in ${result.courseCode} — ${result.courseName}.`);
    } catch (requestError) {
      if (requestError.message.toLowerCase().includes("already enrolled")) {
        setEnrolledCourseIds((current) =>
          current.includes(course.courseId)
            ? current
            : [...current, course.courseId]
        );
      }
      setError(requestError.message);
    } finally {
      setEnrollingId(null);
    }
  }

  return (
    <>
      <PageHeading
        title="Courses"
        description="Courses available to your department and their remaining seats."
        action={
          <button
            className="button button-secondary"
            onClick={refresh}
            disabled={loading}
          >
            {loading ? "Loading…" : "Refresh"}
          </button>
        }
      />

      {notice && <p className="demo-message" role="status">{notice}</p>}
      {error && (
        <div className="panel page-state" role="alert">
          <p>{error}</p>
          <button className="button button-secondary" onClick={refresh}>
            Try again
          </button>
        </div>
      )}

      {loading && <p className="panel page-state">Loading courses…</p>}
      {!loading && !error && !courses.length && (
        <p className="panel page-state">No courses are available for your department yet.</p>
      )}

      {!loading && courses.length > 0 && (
        <div className="course-list">
          {courses.map((course) => {
            const alreadyEnrolled = enrolledCourseIds.includes(course.courseId);
            const notAllocated = course.departmentSeatLimit === 0;
            const full = course.availableSeats === 0;

            return (
              <article className="panel course-card" key={course.courseId}>
                <div className="course-heading">
                  <span className="course-code">{course.code}</span>
                  <h2>{course.name}</h2>
                </div>
                <div className="course-details">
                  <p><span>Total seats</span><strong>{course.totalSeats}</strong></p>
                  <p>
                    <span>Department allocation</span>
                    <strong>{course.departmentAllocationPercent}%</strong>
                  </p>
                  <p>
                    <span>Department seats used</span>
                    <strong>{course.departmentEnrolled} / {course.departmentSeatLimit}</strong>
                  </p>
                  <p><span>Seats remaining</span><strong>{course.availableSeats}</strong></p>
                </div>
                <div className="course-action">
                  {notAllocated ? (
                    <span>This course is not allocated to your department.</span>
                  ) : alreadyEnrolled ? (
                    <span>You are enrolled in this course.</span>
                  ) : full ? (
                    <span>No department seats remain.</span>
                  ) : null}
                  <button
                    className="button button-primary"
                    disabled={alreadyEnrolled || notAllocated || full || enrollingId !== null}
                    onClick={() => enroll(course)}
                  >
                    {enrollingId === course.courseId
                      ? "Enrolling…"
                      : alreadyEnrolled
                        ? "Enrolled"
                        : "Enroll"}
                  </button>
                </div>
              </article>
            );
          })}
        </div>
      )}
    </>
  );
}
