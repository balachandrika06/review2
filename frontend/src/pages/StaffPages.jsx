import { BarChart3, BookOpen, Plus, Users } from "lucide-react";
import { useEffect, useState } from "react";
import { courseApi } from "../api/courseApi";
import { paymentApi } from "../api/paymentApi";
import Button from "../components/Button";
import CourseCard from "../components/CourseCard";
import EmptyState from "../components/EmptyState";
import StatusBadge from "../components/StatusBadge";
import WaitlistPanel from "../components/WaitlistPanel";
import { getErrorMessage } from "../api/client";
import { convertINRToUSD, formatUSDAsINR } from "../utils/currency";

export function InstructorPage() {
  const [courses, setCourses] = useState([]);
  const [showForm, setShowForm] = useState(false);
  const [message, setMessage] = useState("");
  const [form, setForm] = useState({ code: "", title: "", description: "", instructor: "", capacity: 30, tuition: "", deadline: "", startDate: "", endDate: "" });
  const load = () => courseApi.list().then(({ data }) => setCourses(data));
  useEffect(() => { load().catch(() => setMessage("Unable to load your courses.")); }, []);
  const submit = (event) => {
    event.preventDefault();
    courseApi.create({ ...form, capacity: Number(form.capacity), tuition: convertINRToUSD(form.tuition) })
      .then(() => { setMessage("Course created successfully."); setShowForm(false); return load(); })
      .catch(error => setMessage(getErrorMessage(error, "Course could not be created.")));
  };
  const update = (key) => event => setForm({ ...form, [key]: event.target.value });
  return <div className="dashboard-page">
    <div className="dashboard-welcome"><div><span className="eyebrow">INSTRUCTOR STUDIO</span><h1>Shape the next lesson.</h1><p>Create and manage courses for your learners.</p></div><Button onClick={() => setShowForm(!showForm)}><Plus size={17} /> New course</Button></div>
    {message && <div className="inline-success dashboard-message">{message}</div>}
    {showForm && <form className="staff-form dashboard-panel" onSubmit={submit}><div className="panel-heading"><h2>Course details</h2><span className="eyebrow">NEW COURSE</span></div><div className="form-grid"><label>Course code<input required value={form.code} onChange={update("code")} placeholder="CS-201" /></label><label>Title<input required value={form.title} onChange={update("title")} placeholder="Course title" /></label><label className="wide-field">Description<textarea required value={form.description} onChange={update("description")} placeholder="What will learners explore?" /></label><label>Instructor<input required value={form.instructor} onChange={update("instructor")} /></label><label>Capacity<input required type="number" min="1" value={form.capacity} onChange={update("capacity")} /></label><label>Tuition (INR)<input required type="number" min="0" step="0.01" value={form.tuition} onChange={update("tuition")} /></label><label>Enrollment deadline<input required type="date" value={form.deadline} onChange={update("deadline")} /></label><label>Start date<input required type="date" value={form.startDate} onChange={update("startDate")} /></label><label>End date<input required type="date" value={form.endDate} onChange={update("endDate")} /></label></div><Button type="submit">Create course</Button></form>}
    <div className="staff-section-heading"><div><span className="eyebrow">YOUR CATALOG</span><h2>Managed courses</h2></div></div>
    {courses.length ? <div className="course-grid">{courses.map(course => <CourseCard key={course.id} course={course} />)}</div> : <EmptyState title="No courses yet">Create your first course to start building your catalog.</EmptyState>}
    <WaitlistPanel courses={courses} />
  </div>;
}

export function AdminPage() {
  const [courses, setCourses] = useState([]);
  const [payments, setPayments] = useState([]);
  const [error, setError] = useState("");
  useEffect(() => {
    Promise.all([courseApi.list().then(({ data }) => setCourses(data)), paymentApi.all().then(({ data }) => setPayments(data))])
      .catch(e => setError(getErrorMessage(e, "Administrator data is unavailable.")));
  }, []);
  return <div className="dashboard-page"><span className="eyebrow">ADMINISTRATION</span><h1>Platform overview.</h1><p className="page-subtitle">Monitor catalog health and tuition activity across AcademiaX. Payment values are approximate INR conversions at ₹95.22 per USD.</p>{error && <div className="inline-error dashboard-message">{error}</div>}<div className="dashboard-stats"><Stat icon={BookOpen} label="Published courses" value={courses.length} tone="blue" /><Stat icon={Users} label="Seats available" value={courses.reduce((sum, course) => sum + (course.availableSeats ?? 0), 0)} tone="green" /><Stat icon={BarChart3} label="Payments processed" value={payments.length} tone="amber" /></div><WaitlistPanel courses={courses} /><section className="dashboard-panel full-panel"><div className="panel-heading"><div><span className="eyebrow">PAYMENT MONITOR</span><h2>Recent payment activity</h2></div></div>{payments.length ? payments.map(payment => <div className="wide-row" key={payment.id}><div><strong>{payment.studentId}</strong><small>Reference · {payment.reference}</small></div><StatusBadge value={payment.status} /><span>{formatUSDAsINR(payment.amount)}</span></div>) : <EmptyState title="No payments recorded">Payment activity will appear here.</EmptyState>}</section></div>;
}

function Stat({ icon: Icon, label, value, tone }) { return <div className={`dashboard-stat stat-${tone}`}><span><Icon size={19} /></span><div><strong>{value}</strong><small>{label}</small></div></div>; }
