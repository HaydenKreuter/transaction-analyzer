# Transaction Analyzer

Processes a list of financial transactions and produces account-level summaries.

## Requirements

- Java 21 or later

Maven isn't required. The project includes the Maven Wrapper (`mvnw`), which downloads the correct Maven version the first time it runs.

If a JDK isn't already installed, [download one](https://adoptium.net/temurin/releases/?version=21). Then verify that the wrapper is using Java 21 or later:

| macOS / Linux | Windows |
|---|---|
| `./mvnw -version` | `.\mvnw.cmd -version` |

The Windows commands work in both Command Prompt and PowerShell.

## Build

From the project root, build the executable JAR and run the test suite:

| macOS / Linux | Windows |
|---|---|
| `./mvnw clean package` | `.\mvnw.cmd clean package` |

## Run

The application reads `sample-input.json` from the current working directory. Run it from the project root:

| macOS / Linux | Windows |
|---|---|
| `java -jar target/transaction-analyzer.jar` | `java -jar target\transaction-analyzer.jar` |

To analyze a different file, replace `sample-input.json` with your input before running the command. The application currently does not accept a file path as a command-line argument.


## Tests

Run the unit tests with:

| macOS / Linux | Windows |
|---|---|
| `./mvnw test` | `.\mvnw.cmd test` |

## Assumptions

- In addition to the invalid cases in the spec:
  - An `accountId` that's only whitespace is invalid.
  - `amount` must be a number. A numeric string such as `"50"` is accepted; anything else is invalid.
  - `timestamp` is optional. No calculation uses it, so a missing or unparseable timestamp doesn't make a transaction invalid.
- `type` ignores case and surrounding whitespace, so `"CREDIT"` and `" credit "` are both credits.
- `accountId` is case-sensitive and not trimmed. `"A"`, `"a"` and `" A"` are three different accounts.
- Transactions aren't sorted by timestamp. Every reported value is a total, a maximum or a count, so order doesn't change the result.
- A balance of exactly 0 isn't overdrawn.
- `topSpender` ties use Java string ordering, which is case-sensitive (uppercase sorts before lowercase). `topSpender` is `null` when no account has any debits, including when the input is empty.
- Input that isn't a JSON array stops the program with an error.

## Design choices and tradeoffs

- For simplicity, TransactionAnalyzer both builds the accounts from the transactions and reports on them. In a real application, I'd apply transactions to accounts upstream, and the report would be a read-only query over the stored balances.