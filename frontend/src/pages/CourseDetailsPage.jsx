import { ArrowLeft, CalendarDays, CheckCircle2, Clock3, Users } from "lucide-react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { useEffect, useState } from "react";
import { courseApi } from "../api/courseApi";
import { enrollmentApi } from "../api/enrollmentApi";
import { getErrorMessage } from "../api/client";
import { useAuth } from "../context/AuthContext";
import Button from "../components/Button";
import { formatUSDAsINR } from "../utils/currency";

export default function CourseDetailsPage() {
  const { id } = useParams(); const { user } = useAuth(); const navigate = useNavigate();
  const [course, setCourse] = useState(null); const [message, setMessage] = useState(""); const [loading, setLoading] = useState(false);
  useEffect(() => { courseApi.get(id).then(({ data }) => setCourse(data)).catch(() => setMessage("This course could not be found.")); }, [id]);
  if (!course) return <main className="page-center">{message || "Loading course..."}</main>;
  const enroll = () => { if (!user) return navigate("/login"); setLoading(true); enrollmentApi.create(id).then(({ data }) => setMessage(data.status === "WAITLISTED" ? "You have joined the priority waitlist. We’ll reserve a seat automatically when one opens." : "Your seat is reserved. Complete payment from your workspace.")).catch(e => setMessage(getErrorMessage(e, "We couldn't reserve this seat."))).finally(() => setLoading(false)); };
  const seats = course.availableSeats ?? course.capacity;
  return <main className="details-page"><Link to="/courses" className="back-link"><ArrowLeft size={16} /> Back to catalog</Link><div className="details-layout"><div><span className="course-code">{course.code}</span><h1>{course.title}</h1><p className="details-intro">{course.description}</p><div className="details-instructor"><span className="instructor-avatar">{course.instructor?.slice(0, 1)}</span><div><small>Course instructor</small><strong>{course.instructor}</strong></div></div><div className="details-section"><span className="eyebrow">WHAT YOU’LL GET</span><div className="benefit-list"><p><CheckCircle2 size={17} /> A structured, expert-led learning experience</p><p><CheckCircle2 size={17} /> Practical skills you can apply immediately</p><p><CheckCircle2 size={17} /> Access to the AcademiaX student workspace</p></div></div></div><aside className="enroll-card"><div className="enroll-price"><small>Approximate tuition (INR)</small><strong>{formatUSDAsINR(course.tuition)}</strong></div><div className="availability"><div><span><Users size={16} /> Available seats</span><b>{seats} / {course.capacity}</b></div><div className="progress"><span style={{ width: `${Math.max(4, (seats / course.capacity) * 100)}%` }} /></div></div><div className="enroll-facts"><span><CalendarDays size={16} /><b>Enrollment deadline</b><small>{course.deadline}</small></span><span><Clock3 size={16} /><b>Course dates</b><small>{course.startDate} – {course.endDate}</small></span></div><Button onClick={enroll} loading={loading}>{seats ? "Reserve my seat" : "Join waitlist"}</Button>{message && <div className={message.startsWith("Your") || message.startsWith("You have") ? "inline-success" : "inline-error"}>{message}</div>}<small className="secure-note">Approx. ₹95.22 per USD · Priority waitlist · Simulated payment</small></aside></div></main>;
}

