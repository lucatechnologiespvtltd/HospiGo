import type { LucideIcon } from 'lucide-react';

type MetricTileProps = {
  label: string;
  value: string;
  change: string;
  icon: LucideIcon;
  tone: 'blue' | 'teal' | 'amber' | 'rose';
};

export function MetricTile({ label, value, change, icon: Icon, tone }: MetricTileProps) {
  return (
    <section className={`metric metric-${tone}`}>
      <div>
        <p>{label}</p>
        <strong>{value}</strong>
        <span>{change}</span>
      </div>
      <Icon aria-hidden="true" size={22} />
    </section>
  );
}
