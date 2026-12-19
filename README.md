# Student Records Management System

A small full-stack project for managing student records.

| Layer    | Technology                                   |
| -------- | -------------------------------------------- |
| Database | MySQL (table with an auto-increment primary key) |
| Backend  | Java 17+ with JDBC (CRUD) behind a small REST API |
| Frontend | React (Vite) with React Router               |
| Source   | Git / GitHub                                 |

## Features

- **Add** a student (form with client-side and server-side validation)
- **View** all students in a table, with search
- **Update** a student (the same form, pre-filled)
- **Delete** a student (with a confirmation prompt)

### Pages

| Route                  | Page                                   |
| ---------------------- | -------------------------------------- |
| `/`                    | Student list (view, search, edit, delete) |
| `/students/new`        | Add student form with validation       |
| `/students/:id/edit`   | Edit student form (reuses the add form) |

## Project structure

```
student-records-system/
├── database/
│   └── schema.sql                  # creates the database, table and sample rows
├── backend/
│   ├── pom.xml
│   └── src/main/java/com/studentrecords/
│       ├── Main.java               # starts the HTTP server (port 8080)
│       ├── api/StudentHandler.java # REST endpoints
│       ├── dao/StudentDao.java     # JDBC CRUD operations
│       ├── db/Database.java        # JDBC connection settings
│       ├── model/Student.java
│       └── util/StudentValidator.java
├── frontend/
│   ├── package.json
│   ├── vite.config.js              # dev proxy: /api -> http://localhost:8080
│   └── src/
│       ├── App.jsx                 # routes and navigation
│       ├── api.js                  # calls to the Java API
│       ├── validation.js           # form validation rules
│       └── pages/
│           ├── StudentList.jsx
│           └── StudentForm.jsx
├── .gitignore
└── README.md
```

## Prerequisites

- MySQL 8+ (or MariaDB 10.5+)
- JDK 17 or newer and Maven 3.8+
- Node.js 18+ and npm

## Setup and run

### 1. Create the database

```bash
mysql -u root -p < database/schema.sql
```

This creates the `student_records` database, the `students` table and three sample rows.

### 2. Start the Java backend

The backend reads its MySQL settings from environment variables. The defaults are
`root` with an empty password on `localhost:3306`; set these if yours differ.

| Variable      | Default                                                       |
| ------------- | ------------------------------------------------------------- |
| `DB_URL`      | `jdbc:mysql://localhost:3306/student_records?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` |
| `DB_USER`     | `root`                                                        |
| `DB_PASSWORD` | *(empty)*                                                     |
| `PORT`        | `8080`                                                        |

```bash
cd backend

# macOS / Linux
export DB_PASSWORD=your_mysql_password
mvn compile exec:java

# Windows (PowerShell)
$env:DB_PASSWORD = "your_mysql_password"
mvn compile exec:java
```

You should see `Student Records API running at http://localhost:8080/api/students`.

### 3. Start the React frontend

In a second terminal:

```bash
cd frontend
npm install
npm run dev
```

Open <http://localhost:5173>. In development, Vite forwards `/api` requests to the
backend on port 8080, so no CORS configuration is needed.

To create a production build: `npm run build` (output in `frontend/dist`).

## REST API

Base URL: `http://localhost:8080/api/students`

| Method | Path                | Description        | Success |
| ------ | ------------------- | ------------------ | ------- |
| GET    | `/api/students`     | List all students  | 200     |
| GET    | `/api/students/{id}`| Get one student    | 200     |
| POST   | `/api/students`     | Add a student      | 201     |
| PUT    | `/api/students/{id}`| Update a student   | 200     |
| DELETE | `/api/students/{id}`| Delete a student   | 204     |

Example:

```bash
curl -X POST http://localhost:8080/api/students \
  -H "Content-Type: application/json" \
  -d '{"name":"Meena Devi","email":"meena@example.com","age":20,"course":"Mathematics"}'
```

Errors are returned as JSON: `400` for validation problems (with a per-field `errors`
object), `404` when the id does not exist, `409` for a duplicate email, `500` for
database errors.

## Validation rules

Applied in the browser (`frontend/src/validation.js`) and again on the server
(`StudentValidator.java`):

| Field  | Rule                                  |
| ------ | ------------------------------------- |
| Name   | required, 2 to 100 characters         |
| Email  | required, valid format, unique        |
| Age    | required, whole number from 15 to 100 |
| Course | required, up to 100 characters        |

## Uploading to GitHub

1. Create an empty repository on GitHub (no README or .gitignore, since this project has both).
2. From the project root:

```bash
git init
git add .
git commit -m "Student Records Management System"
git branch -M main
git remote add origin https://github.com/<your-username>/<your-repo>.git
git push -u origin main
```

Your MySQL password is never stored in the code (it comes from `DB_PASSWORD`), and
`.gitignore` excludes `node_modules`, build output and `.env` files.

## Troubleshooting

- **"Cannot reach the server" in the browser**: the Java backend is not running on port 8080.
- **500 "Database error"**: MySQL is not running, the database was not created, or
  `DB_USER` / `DB_PASSWORD` are wrong. The backend console prints the exact JDBC error.
- **`Access denied for user 'root'`**: set `DB_PASSWORD` (or `DB_USER`) before starting the backend.
- **Port already in use**: start the backend with a different `PORT`, and update the
  proxy target in `frontend/vite.config.js` to match.
