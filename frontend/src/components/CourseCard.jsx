import { ArrowUpRight, CalendarDays, Users } from "lucide-react";
import { Link } from "react-router-dom";
import { formatUSDAsINR } from "../utils/currency";

export default function CourseCard({ course }) {
  const seats = course.availableSeats ?? course.capacity;
  return <article className="course-card">
    <div className="course-card-visual"><span>{course.code}</span><ArrowUpRight size={18} /></div>
    <div className="course-card-body">
      <div className="course-card-kicker">{course.instructor}</div>
      <h3>{course.title}</h3>
      <p>{course.description}</p>
      <div className="course-card-details">
        <span><Users size={15} /> {seats} seats left</span>
        <span><CalendarDays size={15} /> Ends {course.endDate}</span>
      </div>
      <div className="course-card-footer">
        <strong>≈ {formatUSDAsINR(course.tuition)}</strong>
        <Link className="text-link" to={`/courses/${course.id}`}>View course <ArrowUpRight size={15} /></Link>
      </div>
    </div>
  </article>;
}

