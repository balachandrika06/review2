import { BookOpen, CreditCard, LayoutDashboard, LogOut, Settings, UserRound, X } from "lucide-react";
import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import Logo from "../components/Logo";

export default function AppLayout() {
  const { user, signOut } = useAuth();
  const navigate = useNavigate();
  const logout = () => { signOut(); navigate("/"); };
  const links = user?.role === "INSTRUCTOR" ? [
    { to: "/dashboard/instructor", label: "Course studio", icon: BookOpen },
    { to: "/dashboard/profile", label: "Profile", icon: UserRound },
  ] : user?.role === "ADMIN" ? [
    { to: "/dashboard/admin", label: "Platform overview", icon: LayoutDashboard },
    { to: "/dashboard/profile", label: "Profile", icon: UserRound },
  ] : [
    { to: "/dashboard", label: "Overview", icon: LayoutDashboard },
    { to: "/dashboard/enrollments", label: "My enrollments", icon: BookOpen },
    { to: "/dashboard/payments", label: "Payments", icon: CreditCard },
    { to: "/dashboard/profile", label: "Profile", icon: UserRound },
  ];
  return <div className="app-shell">
    <aside className="app-sidebar">
      <div className="sidebar-top"><Logo /><button className="sidebar-close"><X size={18} /></button></div>
      <p className="sidebar-label">Workspace</p>
      <nav className="sidebar-nav">{links.map(({ to, label, icon: Icon }) => <NavLink key={to} to={to} end={to === "/dashboard"}><Icon size={18} />{label}</NavLink>)}</nav>
      <div className="sidebar-bottom"><div className="sidebar-help"><Settings size={17} /><span><b>Need help?</b><small>Visit the support centre</small></span></div><button className="sidebar-signout" onClick={logout}><LogOut size={17} /> Sign out</button></div>
    </aside>
    <div className="app-main"><header className="app-header"><div><span className="app-header-title">{user?.role === "ADMIN" ? "Administrator console" : user?.role === "INSTRUCTOR" ? "Instructor studio" : "Student workspace"}</span><span className="app-header-subtitle">Fall semester 2026</span></div><div className="profile-chip"><span>{user?.name?.slice(0, 1).toUpperCase()}</span><div><b>{user?.name}</b><small>{user?.role || "Student"}</small></div></div></header><main className="workspace"><Outlet /></main></div>
  </div>;
}
