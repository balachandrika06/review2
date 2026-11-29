import { ArrowRight, BookOpen, CreditCard, GraduationCap, Plus, WalletCards } from "lucide-react";
import { Link, Navigate } from "react-router-dom";
import { useEffect, useState } from "react";
import { enrollmentApi } from "../api/enrollmentApi";
import { paymentApi } from "../api/paymentApi";
import StatusBadge from "../components/StatusBadge";
import EmptyState from "../components/EmptyState";
import Button from "../components/Button";
import { getErrorMessage } from "../api/client";
import { useAuth } from "../context/AuthContext";

export default function DashboardPage() {
  const { user } = useAuth(); const [enrollments, setEnrollments] = useState([]); const [payments, setPayments] = useState([]); const [message, setMessage] = useState(""); const [paying, setPaying] = useState(null);
  if (user?.role === "INSTRUCTOR") return <Navigate to="/dashboard/instructor" replace />;
  if (user?.role === "ADMIN") return <Navigate to="/dashboard/admin" replace />;
  const refresh = () => Promise.all([enrollmentApi.mine().then(({ data }) => setEnrollments(data)), paymentApi.mine().then(({ data }) => setPayments(data))]);
  useEffect(() => { refresh().catch(() => setMessage("We couldn't load your latest activity.")); }, []);
  const pay = (enrollment) => { setPaying(enrollment.id); paymentApi.pay(enrollment.id).then(() => { setMessage("Payment completed successfully."); return refresh(); }).catch(e => setMessage(getErrorMessage(e, "Payment could not be completed."))).finally(() => setPaying(null)); };
  const cancel = (enrollment) => enrollmentApi.cancel(enrollment.id).then(() => { setMessage("Enrollment cancelled."); return refresh(); }).catch(e => setMessage(getErrorMessage(e, "Enrollment could not be cancelled.")));
  const pending = enrollments.filter(e => e.status === "PENDING_PAYMENT").length; const successful = payments.filter(p => p.status === "SUCCESS").length;
  return <div className="dashboard-page"><div className="dashboard-welcome"><div><span className="eyebrow">OVERVIEW</span><h1>Good morning, {user?.name?.split(" ")[0]}.</h1><p>Here’s your learning snapshot for the fall semester.</p></div><Link className="button button-primary" to="/courses"><Plus size={17} /> Find a course</Link></div>{message && <div className={message.includes("could not") ? "inline-error dashboard-message" : "inline-success dashboard-message"}>{message}</div>}<div className="dashboard-stats"><Stat icon={BookOpen} label="Active enrollments" value={enrollments.filter(e => e.status !== "CANCELLED").length} tone="blue" /><Stat icon={WalletCards} label="Pending payments" value={pending} tone="amber" /><Stat icon={CreditCard} label="Completed payments" value={successful} tone="green" /></div><div className="dashboard-columns"><section className="dashboard-panel"><div className="panel-heading"><div><span className="eyebrow">YOUR LEARNING</span><h2>Recent enrollments</h2></div><Link className="text-link" to="/dashboard/enrollments">View all <ArrowRight size={15} /></Link></div>{enrollments.length ? enrollments.slice(0, 4).map(e => <EnrollmentRow key={e.id} enrollment={e} onPay={pay} onCancel={cancel} paying={paying === e.id} />) : <EmptyState title="Your learning story starts here"><Link to="/courses">Explore the course catalog</Link> to find your first course.</EmptyState>}</section><section className="dashboard-panel next-step"><div className="next-step-art"><GraduationCap size={28} /></div><span className="eyebrow">KEEP GOING</span><h2>There’s more to discover.</h2><p>Find a course that challenges your thinking and fits your goals.</p><Link className="text-link" to="/courses">Explore the catalog <ArrowRight size={15} /></Link></section></div></div>;
}
function Stat({ icon: Icon, label, value, tone }) { return <div className={`dashboard-stat stat-${tone}`}><span><Icon size={19} /></span><div><strong>{value}</strong><small>{label}</small></div></div>; }
export function EnrollmentRow({ enrollment, onPay, onCancel, paying }) { const canCancel = ["WAITLISTED", "PENDING_PAYMENT", "PAYMENT_FAILED"].includes(enrollment.status); return <div className="enrollment-row"><span className="enrollment-icon"><BookOpen size={18} /></span><div className="enrollment-info"><strong>{enrollment.courseTitle}</strong><small>{enrollment.status === "WAITLISTED" ? `Waitlist priority ${enrollment.priority ?? 0} · Joined ` : "Enrolled "}{new Date(enrollment.createdAt).toLocaleDateString()}</small></div><StatusBadge value={enrollment.status} />{enrollment.status === "PENDING_PAYMENT" && <Button size="sm" onClick={() => onPay(enrollment)} loading={paying}>Pay now</Button>}{canCancel && <Button size="sm" onClick={() => onCancel(enrollment)}>Cancel</Button>}</div>; }
