import type { SensorStatus } from '@/types';

const STYLES: Record<SensorStatus, string> = {
  ACTIVE: 'bg-green-100 text-green-800',
  INACTIVE: 'bg-gray-100 text-gray-700',
  FAULT: 'bg-red-100 text-red-800',
};

export function StatusBadge({ status }: { status: SensorStatus }) {
  return (
    <span
      className={`inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-medium ${STYLES[status]}`}
    >
      {status}
    </span>
  );
}
