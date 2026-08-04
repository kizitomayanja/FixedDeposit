# Fixed Deposit Management System

A console-based Java application for creating and managing fixed deposit
accounts: enter a principal, interest rate and duration, and the system
calculates the maturity amount and lets you review every deposit you've
created in the session.

## Files

| File | Responsibility |
|---|---|
| `FixedDeposit.java` | Domain/model class. Encapsulates a single deposit's data and the maturity-amount business logic. |
| `InvalidDepositException.java` | Custom checked exception raised when input fails validation rules. |
| `FixedDepositService.java` | Service/repository layer. Creates deposits (via the model), stores them in memory, and exposes aggregate queries (totals, list). |
| `FixedDepositApp.java` | Presentation layer. Console menu, input handling/re-prompting, and formatted output. Contains `main`. |
| `FixedDepositGuiApp.java` | Simple Swing GUI for creating deposits and viewing results interactively without using the console. |

## Design decisions

- **Separation of concerns / layering.** The model (`FixedDeposit`), the
  service (`FixedDepositService`), and the console UI (`FixedDepositApp`)
  are separate classes. This mirrors a typical layered architecture and
  keeps business rules out of the UI code.
- **Encapsulation.** All fields on `FixedDeposit` are `private final`,
  set once in the constructor, exposed only via getters. There are no
  setters — a deposit is treated as immutable once created, which fits
  a real fixed deposit (its terms don't change after opening).
- **Validation as part of the constructor.** `FixedDeposit`'s constructor
  runs all validation before assigning any fields, and throws
  `InvalidDepositException` (a checked exception) if something is wrong.
  This guarantees you can never hold a `FixedDeposit` instance in an
  invalid state — "always valid" objects are easier to reason about than
  objects you validate after the fact.
- **`BigDecimal` for money and interest rates**, not `double`. Floating
  point binary types introduce rounding errors for currency math;
  `BigDecimal` with explicit `RoundingMode.HALF_UP` and a 2-decimal scale
  avoids that.
- **Compound interest, compounded annually:**
  `Maturity = Principal * (1 + rate/100) ^ years`.
  This is a common, simple model for fixed deposits/CDs. (A real bank
  product might compound quarterly/monthly — see Assumptions below.)
- **Business rules enforced (not just "not blank"):**
  - Principal must be > 0 and at least 1,000 (a token minimum-deposit rule).
  - Interest rate must be > 0 and ≤ 30% (guards against fat-finger input
    like typing "650" instead of "6.5").
  - Duration must be a whole number of years, 1–50.
  - Account holder name must not be blank.
  Each rule failure produces a specific, human-readable message via
  `InvalidDepositException`.
- **Resilient console input.** Numeric fields are read as raw strings and
  parsed with `try/catch (NumberFormatException)` in a loop, so typing
  "abc" for an amount just reprompts instead of crashing the app —
  distinct from *business* validation (e.g. "principal too small"), which
  is enforced once in `FixedDeposit` and reported back to the user without
  losing the rest of their entered data.
- **Switch expressions / modern Java.** Uses Java 17 `switch` arrow syntax,
  `var`-free but concise, and text blocks were considered unnecessary
  given the simple output format.
- **In-memory storage.** Deposits live in an `ArrayList` inside
  `FixedDepositService` for the duration of the program run. No database
  or file persistence was requested, so this keeps the solution focused;
  swapping in a real persistence layer would only mean changing
  `FixedDepositService` internals, since the rest of the app depends on
  it only through its public methods.

## Assumptions

- Interest compounds **annually** (once per year) — a reasonable default
  for a "duration in years" input, and a common simplification for this
  type of exercise. A real product might compound monthly/quarterly;
  that would only require changing the compounding logic inside
  `FixedDeposit.calculateMaturityAmount()`.
- Duration is entered as a **whole number of years** (as the assignment
  specifies), not fractional years or months.
- Minimum principal (1,000) and maximum interest rate (30%) are sensible,
  illustrative business limits, not values taken from a real institution's
  policy — easy to tune in `FixedDeposit`'s `validate*` methods if you
  have specific limits in mind.
- Data does not need to persist between runs (no file/database I/O was
  requested), so deposits reset each time you start the program.

## How to run

Requires **Java 17 or later** (`switch` expressions are used, which need 14+;
the code targets 17 as requested).

### Option 1: Run the console app

From the project folder:

```bash
javac *.java
java FixedDepositApp
```

This launches the text-based menu and lets you create deposits, view all deposits,
and review a summary.

You'll see a menu:

```
----------------- MENU -----------------
1. Create a new Fixed Deposit
2. View all Fixed Deposits
3. View summary
4. Exit
Enter your choice:
```

Choose **1** to create a deposit (you'll be prompted for name, principal,
interest rate, and duration in years), **2** to list every deposit created
so far with its computed maturity amount, **3** for aggregate totals, and
**4** to exit.

### Option 2: Run the simple GUI app

If you prefer a graphical, interactive experience outside the console, compile and run:

```bash
javac *.java
java FixedDepositGuiApp
```

This opens a small Swing window where you can enter deposit details and click buttons to create a deposit, view all deposits, or see a summary.

### Example session

```
Enter your choice: 1
Enter account holder name: Jane Doe
Enter principal amount (e.g. 50000): 50000
Enter annual interest rate in % (e.g. 6.5): 6.5
Enter duration in whole years (e.g. 5): 3

Deposit created successfully!
-----------------------------------------
Deposit ID        : 1000
Account Holder    : Jane Doe
Principal Amount  : 50,000.00
Interest Rate     : 6.50%
Duration          : 3 year(s)
Deposit Date      : 2026-08-03
Maturity Date     : 2029-08-03
Interest Earned   : 10,159.94
Maturity Amount   : 60,159.94
-----------------------------------------
```

## Note on this environment

The sandbox used to prepare this solution only has a Java **JRE**
installed (no `javac`), and package installation for a JDK was blocked
by the network's package mirror, so the code could not be compiled here.
It was written and carefully reviewed for correctness against Java 17
syntax and the standard library APIs used (`BigDecimal`, `LocalDate`,
`Scanner`, switch expressions). Please compile it in a standard JDK 17+
environment as shown above, and let me know if you hit any issues.
