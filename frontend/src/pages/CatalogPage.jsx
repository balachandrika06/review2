import { Filter, Search, SlidersHorizontal } from "lucide-react";
import { useEffect, useState } from "react";
import CourseCard from "../components/CourseCard";
import EmptyState from "../components/EmptyState";
import { courseApi } from "../api/courseApi";

export default function CatalogPage() {
  const [courses, setCourses] = useState([]);
  const [query, setQuery] = useState("");
  const [loading, setLoading] = useState(true);
  useEffect(() => { setLoading(true); courseApi.list({ search: query }).then(({ data }) => setCourses(data)).catch(() => setCourses([])).finally(() => setLoading(false)); }, [query]);
  return <main className="catalog-page"><div className="catalog-hero"><div><span className="eyebrow">ACADEMIC CATALOG</span><h1>Find the course<br /><em>that moves you.</em></h1><p>Learn from experts, connect your curiosity to opportunity, and build skills that stay with you.</p></div><div className="catalog-stat"><Badge value="120+" label="courses available" /><Badge value="98%" label="learner satisfaction" /></div></div><div className="catalog-toolbar"><div className="catalog-search"><Search size={18} /><input value={query} onChange={(e) => setQuery(e.target.value)} placeholder="Search by title or course code" aria-label="Search courses" /></div><button className="filter-button"><SlidersHorizontal size={17} /> Filters <span>0</span></button></div>{loading ? <div className="loading-grid">{[1, 2, 3].map(i => <div className="skeleton-card" key={i} />)}</div> : courses.length ? <div className="course-grid">{courses.map(course => <CourseCard key={course.id} course={course} />)}</div> : <EmptyState title="No courses found">Try a different search term or browse the full catalog.</EmptyState>}</main>;
}
function Badge({ value, label }) { return <div><strong>{value}</strong><span>{label}</span></div>; }

