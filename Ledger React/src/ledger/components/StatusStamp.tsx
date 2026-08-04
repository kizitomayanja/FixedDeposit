import { CheckCircle2, Clock3, AlertTriangle, type LucideIcon } from 'lucide-react';
import type { CSSProperties } from 'react';
import type { TransactionStatus } from '../types';

interface StatusStampProps {
  status: TransactionStatus;
  size?: 'sm' | 'md';
}

interface StatusConfig {
  color: string;
  icon: LucideIcon;
  label: TransactionStatus;
}

const STATUS_CONFIG: Record<TransactionStatus, StatusConfig> = {
  Settled: { color: 'var(--settled)', icon: CheckCircle2, label: 'Settled' },
  Pending: { color: 'var(--pending)', icon: Clock3, label: 'Pending' },
  Disputed: { color: 'var(--disputed)', icon: AlertTriangle, label: 'Disputed' },
};

export function StatusStamp({ status, size = 'md' }: StatusStampProps) {
  const config = STATUS_CONFIG[status];
  const Icon = config.icon;

  return (
    <span className={`stamp stamp--${size}`} style={{ '--stamp-color': config.color } as CSSProperties}>
      <Icon size={size === 'sm' ? 11 : 13} strokeWidth={2.4} />
      {config.label}
    </span>
  );
}
