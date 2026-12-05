# iTrust Desktop (Java Swing, MVC)

## Screenshots
| | |
|---|---|
| ![Login](docs/screenshots/01-login.png) | ![Dashboard](docs/screenshots/02-admin-dashboard.png) |
| ![Phones](docs/screenshots/03-phones-management.png) | ![Billing](docs/screenshots/05-billing.png) |

## Layout
| Package | Responsibility |
|---|---|
| `view` | `LoginView`, `MainWindow` (sidebar shell) and `view.pages.*` (one page per feature) |
| `ui` | Reusable modern UI kit: `Theme`, `Card`, `Fields`, `Tables`, `Async` |
| `controller` | Validation + orchestration; never touches JDBC directly |
| `dao` | All SQL (parameterised, try-with-resources) |
| `model` | Plain domain objects |
| `config`, `util`, `exception` | Config loading, password hashing, unchecked `DataAccessException` |

## Setup
1. `ALTER TABLE users MODIFY password VARCHAR(255) NOT NULL;` (see `docs/schema.sql`).
2. Copy `db.properties.example` to `db.properties` and set credentials (or use `ITRUST_DB_URL/USER/PASSWORD` env vars).
3. Add the MySQL Connector/J jar to the classpath (`nbproject/project.properties` points at a local path; adjust it).
4. Existing plaintext passwords are upgraded to salted PBKDF2 hashes automatically on each user's next login.

## Self-check
```
javac -d out -sourcepath src test/util/PasswordHasherCheck.java
java -ea -cp out util.PasswordHasherCheck
```

## Notes
- The old NetBeans form screens were replaced; copies are in `old_views_backup/` (safe to delete).
- Bookings, Refunds, Condition Reports and Repair Updates have no DB tables yet; they run in memory in "preview mode" (`RecordsPage`).
