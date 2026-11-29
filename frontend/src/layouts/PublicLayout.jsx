import { Menu, X } from "lucide-react";
import { useState } from "react";
import { Link, Outlet, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import Logo from "../components/Logo";

export default function PublicLayout({ children }) {
  const [open, setOpen] = useState(false);
  const { user, signOut } = useAuth();
  const navigate = useNavigate();
  const logout = () => { signOut(); navigate("/"); };
  return <div className="site-shell">
    <header className="public-nav">
      <Logo />
      <button className="menu-toggle" onClick={() => setOpen(!open)} aria-label="Toggle navigation">{open ? <X /> : <Menu />}</button>
      <nav className={`public-links ${open ? "is-open" : ""}`}>
        <Link to="/courses" onClick={() => setOpen(false)}>Explore courses</Link>
        <Link to="/#how-it-works" onClick={() => setOpen(false)}>How it works</Link>
        {user ? <><Link to="/dashboard" onClick={() => setOpen(false)}>My workspace</Link><button className="nav-logout" onClick={logout}>Sign out</button></> :
          <><Link to="/login" onClick={() => setOpen(false)}>Sign in</Link><Link className="button button-sm button-primary" to="/register" onClick={() => setOpen(false)}>Get started</Link></>}
      </nav>
    </header>
    <Outlet />
    <footer className="site-footer"><Logo compact /><span>© 2026 AcademiaX Digital Learning</span><span>Secure enrollment for ambitious learners.</span></footer>
  </div>;
}
