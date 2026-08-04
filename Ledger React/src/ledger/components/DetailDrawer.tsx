import { Ban, X } from 'lucide-react';
import { StatusStamp } from './StatusStamp';
import { formatAmount, formatDate } from '../utils';
import type { Transaction } from '../types';

interface DetailDrawerProps {
  transaction: Transaction | null;
  onClose: () => void;
  onDispute: (id: string) => void;
}

export function DetailDrawer({ transaction, onClose, onDispute }: DetailDrawerProps) {
  if (!transaction) return null;

  const isIncome = transaction.amount > 0;
  const canDispute = transaction.status !== 'Disputed' && transaction.category !== 'Income' && transaction.category !== 'Transfer';
  const fields: Array<[string, string]> = [
    ['Transaction ID', transaction.id],
    ['Reference', transaction.referenceId],
    ['Account', transaction.account],
    ['Transaction date', formatDate(transaction.date)],
    ['Posted date', transaction.postedDate ? formatDate(transaction.postedDate) : 'Awaiting settlement'],
    ['Category', transaction.category],
  ];

  return (
    <>
      <div className="scrim" onClick={onClose} />
      <aside className="drawer" role="dialog" aria-label="Transaction details">
        <div className="drawer__head">
          <span className="drawer__eyebrow">Transaction detail</span>
          <button className="icon-btn" onClick={onClose} aria-label="Close panel">
            <X size={18} />
          </button>
        </div>

        <div className="drawer__amount-row">
          <div>
            <div className="drawer__merchant">{transaction.merchant}</div>
            <div className="drawer__desc">{transaction.description}</div>
          </div>
          <div className={`drawer__amount ${isIncome ? 'is-credit' : 'is-debit'}`}>{formatAmount(transaction.amount)}</div>
        </div>

        <StatusStamp status={transaction.status} />

        <dl className="drawer__meta">
          {fields.map(([label, value]) => (
            <div className="drawer__meta-row" key={label}>
              <dt>{label}</dt>
              <dd>{value}</dd>
            </div>
          ))}
        </dl>

        {transaction.notes ? (
          <div className="drawer__notes">
            <span className="drawer__notes-label">Notes</span>
            <p>{transaction.notes}</p>
          </div>
        ) : null}

        <div className="drawer__actions">
          <button
            className={`dispute-btn ${transaction.status === 'Disputed' ? 'is-disabled' : ''}`}
            disabled={!canDispute}
            onClick={() => onDispute(transaction.id)}
          >
            <Ban size={15} strokeWidth={2.3} />
            {transaction.status === 'Disputed' ? 'Dispute filed' : 'Dispute charge'}
          </button>
          {!canDispute && transaction.status !== 'Disputed' && (
            <p className="drawer__hint">Income and transfers can't be disputed.</p>
          )}
        </div>
      </aside>
    </>
  );
}
