import { useEffect, useState } from "react";
import { enrollmentApi } from "../api/enrollmentApi";
import { paymentApi } from "../api/paymentApi";
import EmptyState from "../components/EmptyState";
import StatusBadge from "../components/StatusBadge";
import Button from "../components/Button";
import { getErrorMessage } from "../api/client";
import { useAuth } from "../context/AuthContext";
import { formatUSDAsINR } from "../utils/currency";

export function EnrollmentsPage() {
  const [items, setItems] = useState([]); const [error, setError] = useState("");
  const load = () => enrollmentApi.mine().then(({ data }) => setItems(data));
  useEffect(() => { load().catch(() => setError("Enrollments could not be loaded.")); }, []);
  const cancel = (id) => enrollmentApi.cancel(id).then(load).catch(e => setError(getErrorMessage(e, "Enrollment could not be cancelled.")));
  return <div className="dashboard-page"><span className="eyebrow">LEARNING</span><h1>My enrollments</h1><p className="page-subtitle">Track your course seats and payment status in one place.</p>{error && <div className="inline-error dashboard-message">{error}</div>}<section className="dashboard-panel full-panel">{items.length ? items.map(item => <div className="wide-row" key={item.id}><div><strong>{item.courseTitle}</strong><small>{item.status === "WAITLISTED" ? `Priority ${item.priority ?? 0} · Waiting for a seat` : `Enrollment ID · ${item.id.slice(0, 8)}`}</small></div><StatusBadge value={item.status} />{["WAITLISTED", "PENDING_PAYMENT", "PAYMENT_FAILED"].includes(item.status) && <Button size="sm" onClick={() => cancel(item.id)}>Cancel</Button>}<span>{new Date(item.createdAt).toLocaleDateString()}</span></div>) : <EmptyState title="No enrollments yet">Your courses will appear here.</EmptyState>}</section></div>;
}
export function PaymentsPage() {
  const [items, setItems] = useState([]); useEffect(() => { paymentApi.mine().then(({ data }) => setItems(data)); }, []);
  return <div className="dashboard-page"><span className="eyebrow">FINANCE</span><h1>Payment history</h1><p className="page-subtitle">Approximate INR amounts at ₹95.22 per USD. Simulated payments remain in USD.</p><section className="dashboard-panel full-panel">{items.length ? items.map(item => <div className="wide-row" key={item.id}><div><strong>{formatUSDAsINR(item.amount)}</strong><small>Reference · {item.reference}</small></div><StatusBadge value={item.status} /><span>{new Date(item.createdAt).toLocaleDateString()}</span></div>) : <EmptyState title="No payments yet">Payment receipts will appear here after enrollment.</EmptyState>}</section></div>;
}
export function ProfilePage() { const { user } = useAuth(); return <div className="dashboard-page"><span className="eyebrow">ACCOUNT</span><h1>Your profile</h1><p className="page-subtitle">The account details connected to your AcademiaX workspace.</p><section className="profile-card"><span className="profile-large">{user?.name?.slice(0, 1)}</span><div><h2>{user?.name}</h2><p>{user?.email}</p><span className="status-badge status-confirmed">{user?.role || "STUDENT"}</span></div></section></div>; }

