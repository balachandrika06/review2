import { useEffect, useState } from "react";
import { enrollmentApi } from "../api/enrollmentApi";
import { getErrorMessage } from "../api/client";
import Button from "./Button";
import EmptyState from "./EmptyState";
import StatusBadge from "./StatusBadge";

export default function WaitlistPanel({ courses = [] }) {
  const [courseId, setCourseId] = useState("");
  const [courseSelectionInitialized, setCourseSelectionInitialized] = useState(false);
  const [items, setItems] = useState([]);
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(null);
  const [allocating, setAllocating] = useState(false);
  const [actionMessage, setActionMessage] = useState("");
  const [demoAllocatedIds, setDemoAllocatedIds] = useState([]);

  const load = () => enrollmentApi.waitlist(courseId)
    .then(({ data }) => { setItems(data); setError(""); })
    .catch(() => setError("The waitlist could not be loaded."));

  useEffect(() => { load(); }, [courseId]);
  useEffect(() => {
    if (!courseSelectionInitialized && courses.length) {
      setCourseId(courses[0].id);
      setCourseSelectionInitialized(true);
    }
  }, [courses, courseSelectionInitialized]);

  const changePriority = (item, priority) => {
    if (item.demo) return;
    setSaving(item.id);
    enrollmentApi.setPriority(item.id, Number(priority))
      .then(load)
      .catch(() => setError("Priority could not be updated."))
      .finally(() => setSaving(null));
  };

  const allocateNext = () => {
    if (!courseId) return;
    setAllocating(true);
    setActionMessage("");
    if (!items.length) {
      const candidate = sampleItems.find(item => !demoAllocatedIds.includes(`${courseId}:${item.id}`));
      if (candidate) {
        setDemoAllocatedIds(current => [...current, `${courseId}:${candidate.id}`]);
        setActionMessage(`Sample seat allocated to ${candidate.studentId}. The sample student is ready to pay.`);
      } else {
        setActionMessage("No students remain in this sample waitlist.");
      }
      setAllocating(false);
      return;
    }
    enrollmentApi.allocateNext(courseId)
      .then(({ data }) => {
        setActionMessage(`Seat allocated to ${data.studentId}. They can now complete payment.`);
        return load();
      })
      .catch(error => setActionMessage(getErrorMessage(error, "A seat could not be allocated.")))
      .finally(() => setAllocating(false));
  };

  const sampleCourse = courses.find(course => course.id === courseId) || courses[0];
  const sampleItems = sampleCourse ? [
    { id: "demo-waitlist-1", courseId: sampleCourse.id, courseTitle: sampleCourse.title, studentId: "maya.sharma@example.edu", status: "WAITLISTED", priority: 80, demo: true },
    { id: "demo-waitlist-2", courseId: sampleCourse.id, courseTitle: sampleCourse.title, studentId: "arjun.patel@example.edu", status: "WAITLISTED", priority: 50, demo: true },
  ].filter(item => !demoAllocatedIds.includes(`${sampleCourse.id}:${item.id}`)) : [];
  const displayItems = items.length ? items : sampleItems;

  return <section className="dashboard-panel full-panel">
    <div className="panel-heading">
      <div><span className="eyebrow">SEAT ALLOCATION</span><h2>Priority waitlist</h2></div>
      <div className="waitlist-actions">
        <label className="waitlist-filter">Course
          <select value={courseId} onChange={event => { setCourseSelectionInitialized(true); setCourseId(event.target.value); setActionMessage(""); }}>
            <option value="">All courses</option>
            {courses.map(course => <option key={course.id} value={course.id}>{course.code} · {course.title}</option>)}
          </select>
        </label>
        <Button size="sm" onClick={allocateNext} loading={allocating} disabled={!courseId}>{courseId ? "Allocate next seat" : "Select a course"}</Button>
      </div>
    </div>
    <p className="waitlist-help">Higher priority scores are allocated first. Students with the same score keep their original signup order. Set a score from 0 to 100 in steps of 10.</p>
    {error && !displayItems.length && !sampleCourse && <div className="inline-error dashboard-message">{error}</div>}
    {actionMessage && <div className={actionMessage.startsWith("Seat allocated") || actionMessage.startsWith("Sample seat allocated") ? "inline-success dashboard-message" : "inline-error dashboard-message"}>{actionMessage}</div>}
    {displayItems.length ? displayItems.map((item, index) => <div className="wide-row waitlist-row" key={item.id}>
      <div><strong>{item.courseTitle}</strong><small>{item.studentId} · Priority {item.priority ?? 0}{courseId ? ` · Queue position ${index + 1}` : ""}</small></div>
      <StatusBadge value={item.status} />
      <label>Priority
        <select aria-label={`Priority for ${item.studentId}`} disabled={item.demo || saving === item.id} value={item.priority ?? 0} onChange={event => changePriority(item, event.target.value)}>
          {[...Array(11)].map((_, score) => <option key={score} value={score * 10}>{score * 10}</option>)}
        </select>
      </label>
    </div>) : sampleCourse ? <EmptyState title="Waitlist is clear">No students are waiting for this course.</EmptyState> : !error && <EmptyState title="No courses available">Create a course to preview the waitlist.</EmptyState>}
  </section>;
}
