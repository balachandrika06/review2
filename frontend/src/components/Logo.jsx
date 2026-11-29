import { ShieldCheck } from "lucide-react";
import { Link } from "react-router-dom";

export default function Logo({ compact = false }) {
  return <Link className={`logo ${compact ? "logo-compact" : ""}`} to="/">
    <span className="logo-mark"><ShieldCheck size={19} /></span>
    {!compact && <span>Academia<span className="logo-accent">X</span></span>}
  </Link>;
}

