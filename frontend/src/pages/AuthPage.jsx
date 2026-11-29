import { ArrowLeft, CheckCircle2, ShieldCheck } from "lucide-react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { useState } from "react";
import { authApi } from "../api/authApi";
import { getErrorMessage } from "../api/client";
import { useAuth } from "../context/AuthContext";
import Button from "../components/Button";
import Logo from "../components/Logo";

export default function AuthPage({ mode = "login" }) {
  const isRegister = mode === "register";
  const [form, setForm] = useState({ name: "", email: "", password: "", role: "STUDENT" });
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const { signIn } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const update = (key) => (e) => setForm({ ...form, [key]: e.target.value });
  const submit = (e) => {
    e.preventDefault();
    setLoading(true);
    setError("");
    const call = isRegister
      ? authApi.register(form)
      : authApi.login({ email: form.email, password: form.password });
    call.then(({ data }) => {
      signIn(data);
      navigate(location.state?.from || "/dashboard");
    }).catch(e => setError(getErrorMessage(e, "Please check your details and try again.")))
      .finally(() => setLoading(false));
  };
  return <div className="auth-page"><div className="auth-brand"><Logo /><Link to="/"><ArrowLeft size={16} /> Back to home</Link></div><div className="auth-layout"><div className="auth-pitch"><span className="eyebrow">ACADEMIAX WORKSPACE</span><h1>A clear path to <em>what’s next.</em></h1><p>Everything you need to discover, teach, and keep moving forward.</p><div className="auth-benefits"><span><CheckCircle2 size={17} /> Role-based learning workspaces</span><span><CheckCircle2 size={17} /> Secure course enrollment</span><span><CheckCircle2 size={17} /> Clear access for every role</span></div></div><form className="auth-card" onSubmit={submit}><div className="auth-card-heading"><span className="auth-icon"><ShieldCheck size={20} /></span><span className="eyebrow">{isRegister ? "CREATE YOUR ACCOUNT" : "WELCOME BACK"}</span><h2>{isRegister ? "Start your journey." : "Sign in to your workspace."}</h2><p>{isRegister ? "Choose the workspace that fits your role." : "Enter your email and password. We’ll open the workspace for your account."}</p></div>{isRegister && <label>Full name<input required value={form.name} onChange={update("name")} placeholder="e.g. Maya Chen" /></label>}{isRegister && <label>Account role<select required value={form.role} onChange={update("role")}><option value="STUDENT">Student</option><option value="INSTRUCTOR">Instructor</option></select></label>}{isRegister && <small className="field-hint">Administrator access is provisioned by the platform owner.</small>}<label>Email address<input required type="email" value={form.email} onChange={update("email")} placeholder="you@example.com" /></label><label>Password<input required type="password" minLength={isRegister ? 8 : undefined} pattern={isRegister ? "(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,72}" : undefined} value={form.password} onChange={update("password")} placeholder={isRegister ? "At least 8 characters" : "Enter your password"} />{isRegister && <small className="field-hint">Use uppercase, lowercase, a number, and a special character.</small>}</label>{error && <div className="inline-error">{error}</div>}<Button type="submit" loading={loading}>{isRegister ? "Create account" : "Sign in"} <span>→</span></Button><p className="auth-switch">{isRegister ? "Already have an account?" : "New to AcademiaX?"} <Link to={isRegister ? "/login" : "/register"}>{isRegister ? "Sign in" : "Create an account"}</Link></p></form></div></div>;
}
