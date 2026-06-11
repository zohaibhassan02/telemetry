interface AlertProps {
  /** Form-level error message (e.g. "Invalid email or password"). */
  message: string;
}

/** Inline, dismissable-looking error banner for form-level failures. */
export function Alert({ message }: AlertProps) {
  return (
    <div
      role="alert"
      className="rounded-md border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700"
    >
      {message}
    </div>
  );
}
