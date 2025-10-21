# UML-Compliant Java Banking (VUB Assignment)

A beginner-friendly Java console app that follows the provided UML:
- `Bank` with `loggedInClient` and `Map<Client, List<Account>>`
- `Client` with `ID` and `PIN`
- `Account` with `accountNumber` and `balance`
- `transfer(Account, Account, double)` as specified by the UML

> This repository is part of a VUB university assignment.

## Features
- 4-digit PIN login; only **one active session** at a time
- Multiple accounts per client
- Three account types (extension):
    - **green**: balance must stay `>= 0`
    - **black**: balance can go down to `-4000`
    - **gold**: unlimited negative balance
- Simple console printing for all actions (beginner style)

## UML
Place the diagram in `docs/uml-bank.png` (or adjust the path), then embed:

![UML Diagram](docs/uml-bank.png)

## How to Run
Requires Java 17+ (or any modern JDK).

```bash
# compile
javac Account.java Client.java Bank.java Main.java

# run
java Main
