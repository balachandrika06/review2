export default function Button({ children, variant = "primary", size = "md", loading = false, ...props }) {
  return <button className={`button button-${variant} button-${size}`} disabled={loading || props.disabled} {...props}>
    {loading ? "Please wait..." : children}
  </button>;
}

