# Equipment Loan System

COMP 371 (Object Oriented Modeling and Design), Fall 2026, Campus Services Management System project.

A Java console application for a campus lab that lends equipment such as laptops, cameras and Arduino kits. Students request a loan, the system approves or rejects it automatically using the borrowing rules, and lab staff record check-outs and returns. Data is stored in MongoDB.

- **Work mode:** Individual
- **Student:** Charan Elamparithi Kala
- **Git repository:** https://github.com/CharanElam/COMP371_Project_ElamparithiKala
- **Demo video:** << add the link before submitting and check it opens for someone else >>

## Requirements

- **JDK:** developed with JDK 23.0.1, compiled with `--release 21`. Requires JDK 21 or newer.
- **Maven:** 3.10.2
- **MongoDB:** MongoDB Atlas (a local MongoDB also works)
- **Libraries** (managed by Maven in `pom.xml`): MongoDB Java driver (sync) 5.5.1, SLF4J no-op 2.0.17, JUnit Jupiter 5.11.4 (tests only)

## MongoDB configuration

The database settings are kept in a file that is **not** in Git, so no credentials are published.

1. Create a free MongoDB Atlas cluster and a database user (Atlas > Database Access).
2. In Atlas > Network Access, allow your current IP address.
3. Create the file `config/mongodb.properties` in the project root with these two lines:
   ```
   mongodb.uri=mongodb+srv://<username>:<password>@<your-cluster>.mongodb.net/
   mongodb.database=comp371_equipment_loan
   ```
4. If your password contains special characters such as `@ : / ? # [ ] %`, percent-encode them (for example, `@` becomes `%40`).

`config/mongodb.properties` is listed in `.gitignore`. Do not commit it.

## Build

From the project root:

```
mvn compile
```

## Run the application

Start the app from the project root, so the program can find `config/mongodb.properties`:

```
mvn compile exec:java
```

On the first run, the program loads sample data into MongoDB: 3 equipment types (Laptop, Camera, Arduino Kit), 5 items (LAP-001, LAP-002, CAM-001, ARD-001, ARD-002) and 3 students:

| Student ID | Name | Level | Status |
|---|---|---|---|
| S1001 | Alex Kim | Undergraduate | Active |
| S1002 | Priya Shah | Postgraduate | Active |
| S1003 | Sam Lee | Undergraduate | Inactive |

Sample data is loaded only when the database has no equipment types, so data from earlier runs is kept.

Menu options: 1 search available equipment, 2 request a loan, 3 check out, 4 return, 5 add an equipment item, 0 exit. Note the loan ID shown when a loan is approved, because check out and return need it.

## Run the automated tests

```
mvn test
```

The tests use in-memory repositories, so they need no database or credentials. They cover borrowing rules BR-1 to BR-4 (including the overdue rule, using a fixed clock) and the loan state rule that blocks a second check out.

## Features

| # | Feature | Actor | Type |
|---|---|---|---|
| F1 | Search available equipment | Student | Supporting |
| F2 | Request loan (approved or rejected automatically) | Student | Core |
| F3 | Check out equipment | Lab Staff | Core |
| F4 | Return equipment | Lab Staff | Core |
| F5 | Add new equipment | Lab Staff | Supporting |

## Business rules

| Rule | Description |
|---|---|
| BR-1 | A student must have Active status to borrow. |
| BR-2 | A student with an overdue loan cannot borrow. |
| BR-3 | Limits depend on student level. Undergraduate: 1 active loan, 7-day loan period. Postgraduate: 3 active loans, 21-day loan period. |
| BR-4 | An item can only be requested if its status is Available. |

## Design overview

Layered architecture. Each layer depends only on the layer below it, and the service layer depends on repository **interfaces**, never on MongoDB classes.

```
ui  ->  service  ->  rule (Strategy)
                 ->  domain (+ domain.state: State)
                 ->  repository (interfaces)  <-  persistence.mongo  ->  MongoDB
                                              <-  repository.memory (tests)
```

| Pattern | Where | Problem it solves |
|---|---|---|
| Repository (required) | `repository`, `repository.memory`, `persistence.mongo` | Keeps storage out of the services; MongoDB can be replaced by in-memory storage in tests |
| Strategy | `rule` | Loan limit and loan length vary by student level |
| State | `domain.state` | Allowed actions depend on the loan's status (Approved, CheckedOut, Returned, Rejected) |

Source code is in `src/main/java/ca/ufv/comp371/equipmentloan/`, organized into the packages `domain`, `domain/state`, `rule`, `repository`, `repository/memory`, `persistence/mongo`, `service` and `ui`.

## Documentation

- [Scope and business rules](docs/scope.md)
- [Use cases](docs/use-cases.md)
- [Design decision record](docs/design-decisions.md)
- UML diagrams (PlantUML sources in `docs/uml/`): domain model, design class diagram, sequence diagram (Request Loan), state diagram (Loan), package view
- << `documentation.pdf` and the traceability table: add when ready >>

## Known limitations

- An approved loan that is never collected stays Approved, and its item stays Reserved. Automatic expiry and cancellation are out of scope.
- The menu has no "list loans" option, so lab staff need the loan ID (shown when the loan is approved) to check out or return an item.
- Not included: priority by year of study or program, waiting queues, fines, notifications, login and passwords.

## Contribution declaration

Individual project. See `contribution-declaration.pdf` in the submission package.

---

## Progress (delete before submitting)

- [x] Scope, use cases, UML diagrams, decision record
- [x] Domain, State, Strategy, repository interfaces, in-memory repositories, services
- [x] MongoDB repositories and config
- [x] Main and console menu, sample data
- [x] JUnit tests (run `mvn test` to confirm they pass)
- [x] Fill in the Run and Test sections above
- [ ] Traceability table, documentation.pdf, contribution declaration
- [ ] Demo video link