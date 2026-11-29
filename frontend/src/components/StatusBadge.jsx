export default function StatusBadge({ value }) {
  const label = value?.replaceAll("_", " ") || "Unknown";
  return <span className={`status-badge status-${value?.toLowerCase()}`}>{label}</span>;
}

