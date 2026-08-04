import { ChevronRight } from 'lucide-react';
import { StatusStamp } from './StatusStamp';
import { formatAmount, formatDate } from '../utils';
import type { Transaction } from '../types';

interface TransactionListProps {
  transactions: Transaction[];
  loading: boolean;
  error: string | null;
  onSelect: (id: string) => void;
}

export function TransactionList({ transactions, loading, error, onSelect }: TransactionListProps) {
  if (loading) {
    return (
      <div className="loading-rows">
        {Array.from({ length: 6 }).map((_, i) => <div className="skeleton-row" key={i} />)}
      </div>
    );
  }

  if (error) {
    return (
      <div className="empty-state">
        <h3>Couldn't load transactions</h3>
        <p>{error}</p>
      </div>
    );
  }

  if (transactions.length === 0) {
    return (
      <div className="empty-state">
        <h3>No matching transactions</h3>
        <p>Try a different search term, category, or turn off "Hide pending."</p>
      </div>
    );
  }

  return (
    <>
      {transactions.map((t) => (
        <div
          key={t.id}
          className={`t-row t-row--${t.status}`}
          onClick={() => onSelect(t.id)}
          role="button"
          tabIndex={0}
          onKeyDown={(e) => {
            if (e.key === 'Enter') onSelect(t.id);
          }}
        >
          <span className="t-date">{formatDate(t.date)}</span>
          <span className="t-desc">
            <div className="t-desc__main">{t.description}</div>
            <div className="t-desc__sub">{t.referenceId}</div>
          </span>
          <span className="t-cat">{t.category}</span>
          <span className={`t-amount ${t.amount > 0 ? 'is-credit' : 'is-debit'}`}>{formatAmount(t.amount)}</span>
          <span>
            <StatusStamp status={t.status} size="sm" />
          </span>
          <span className="t-chevron">
            <ChevronRight size={16} />
          </span>
        </div>
      ))}
    </>
  );
}
