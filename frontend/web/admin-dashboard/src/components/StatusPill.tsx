type StatusPillProps = {
  status: 'Confirmed' | 'Pending' | 'Cancelled' | 'Completed' | 'Verified' | 'Review';
};

export function StatusPill({ status }: StatusPillProps) {
  return <span className={`status status-${status.toLowerCase()}`}>{status}</span>;
}
