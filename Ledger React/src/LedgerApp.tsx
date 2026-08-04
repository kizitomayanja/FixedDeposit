import React, { useCallback, useEffect, useMemo, useState } from 'react';
import { Search } from 'lucide-react';
import { DetailDrawer } from './ledger/components/DetailDrawer';
import { TransactionList } from './ledger/components/TransactionList';
import { mockTransactions } from './ledger/mockTransactions';
import { useDebouncedValue } from './ledger/hooks/useDebouncedValue';
import type { CategoryFilter, Transaction, TransactionCounts, TransactionStatus } from './ledger/types';

const CATEGORIES: CategoryFilter[] = ['All', 'Income', 'Food', 'Utilities', 'Transportation', 'Shopping', 'Entertainment', 'Health', 'Transfer'];

function simulateFetch(): Promise<Transaction[]> {
  return new Promise((resolve) => {
    setTimeout(() => resolve(mockTransactions), 650);
  });
}

export default function LedgerApp(): React.JSX.Element {
  const [transactions, setTransactions] = useState<Transaction[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);

  const [searchInput, setSearchInput] = useState<string>('');
  const debouncedSearch = useDebouncedValue<string>(searchInput, 300);

  const [category, setCategory] = useState<CategoryFilter>('All');
  const [hidePending, setHidePending] = useState<boolean>(false);
  const [selectedId, setSelectedId] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;
    setLoading(true);

    simulateFetch()
      .then((data) => {
        if (!cancelled) {
          setTransactions(data);
          setLoading(false);
        }
      })
      .catch(() => {
        if (!cancelled) {
          setError("Couldn't load transactions.");
          setLoading(false);
        }
      });

    return () => {
      cancelled = true;
    };
  }, []);

  const handleDispute = useCallback((id: string) => {
    setTransactions((prev) => prev.map((t) => (t.id === id ? { ...t, status: 'Disputed' as TransactionStatus } : t)));
  }, []);

  const filtered = useMemo(() => {
    const q = debouncedSearch.trim().toLowerCase();
    return transactions.filter((t) => {
      if (category !== 'All' && t.category !== category) return false;
      if (hidePending && t.status === 'Pending') return false;
      if (q && !(t.description.toLowerCase().includes(q) || t.merchant.toLowerCase().includes(q) || t.referenceId.toLowerCase().includes(q))) return false;
      return true;
    });
  }, [transactions, category, hidePending, debouncedSearch]);

  const counts = useMemo<TransactionCounts>(() => {
    const c: TransactionCounts = { Settled: 0, Pending: 0, Disputed: 0 };
    filtered.forEach((t) => {
      c[t.status] += 1;
    });
    return c;
  }, [filtered]);

  const selected = transactions.find((t) => t.id === selectedId) || null;

  return (
    <div className="ledger-app">
      <div className="shell">
        <div className="masthead">
          <div>
            <h1 className="masthead__title">Checking Ledger</h1>
            <p className="masthead__sub">Transaction history &amp; dispute management</p>
          </div>
          <span className="masthead__account">Checking •••• 4471</span>
        </div>

        <div className="summary-row">
          <span className="summary-chip"><span className="dot dot--settled" /> Settled <strong>{counts.Settled || 0}</strong></span>
          <span className="summary-chip"><span className="dot dot--pending" /> Pending <strong>{counts.Pending || 0}</strong></span>
          <span className="summary-chip"><span className="dot dot--disputed" /> Disputed <strong>{counts.Disputed || 0}</strong></span>
        </div>

        <div className="toolbar">
          <div className="search-field">
            <Search size={15} />
            <input
              type="text"
              placeholder="Search description, merchant, or reference…"
              value={searchInput}
              onChange={(e: React.ChangeEvent<HTMLInputElement>) => setSearchInput(e.target.value)}
            />
          </div>

          <select className="cat-select" value={category} onChange={(e: React.ChangeEvent<HTMLSelectElement>) => setCategory(e.target.value as CategoryFilter)}>
            {CATEGORIES.map((c) => (
              <option key={c} value={c}>{c === 'All' ? 'All categories' : c}</option>
            ))}
          </select>

          <label className="toggle-field" onClick={() => setHidePending((v) => !v)}>
            <span className={`switch ${hidePending ? 'is-on' : ''}`} />
            Hide pending
          </label>
        </div>

        <div className="table-wrap">
          <div className="t-head">
            <span>Date</span>
            <span>Description</span>
            <span>Category</span>
            <span style={{ textAlign: 'right' }}>Amount</span>
            <span>Status</span>
            <span />
          </div>

          <TransactionList transactions={filtered} loading={loading} error={error} onSelect={setSelectedId} />
        </div>
      </div>

      <DetailDrawer transaction={selected} onClose={() => setSelectedId(null)} onDispute={handleDispute} />
    </div>
  );
}
