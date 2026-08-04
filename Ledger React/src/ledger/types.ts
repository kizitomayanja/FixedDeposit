export type TransactionCategory =
  | "Income"
  | "Food"
  | "Utilities"
  | "Transportation"
  | "Shopping"
  | "Entertainment"
  | "Health"
  | "Transfer";

export type TransactionStatus = "Pending" | "Settled" | "Disputed";

export interface Transaction {
  id: string;
  date: string;
  postedDate: string | null;
  description: string;
  merchant: string;
  category: TransactionCategory;
  amount: number;
  status: TransactionStatus;
  account: string;
  referenceId: string;
  notes: string;
}

export type CategoryFilter = "All" | TransactionCategory;

export interface TransactionCounts {
  Settled: number;
  Pending: number;
  Disputed: number;
}
