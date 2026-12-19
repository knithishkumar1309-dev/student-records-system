package com.studentrecords.api;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.studentrecords.dao.StudentDao;
import com.studentrecords.model.Student;
import com.studentrecords.util.StudentValidator;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Map;
import java.util.Optional;

/**
 * REST endpoints over {@link StudentDao}:
 *
 *   GET    /api/students        list all
 *   GET    /api/students/{id}   get one
 *   POST   /api/students        add
 *   PUT    /api/students/{id}   update
 *   DELETE /api/students/{id}   delete
 */
public class StudentHandler implements HttpHandler {

    private static final String BASE = "/api/students";
    private static final int MYSQL_DUPLICATE_ENTRY = 1062;

    private final StudentDao dao = new StudentDao();
    private final Gson gson = new Gson();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        try {
            addCorsHeaders(ex);
            String method = ex.getRequestMethod();

            if ("OPTIONS".equals(method)) {          // CORS preflight
                ex.sendResponseHeaders(204, -1);
                return;
            }

            String rest = ex.getRequestURI().getPath().substring(BASE.length());
            if (rest.endsWith("/")) {
                rest = rest.substring(0, rest.length() - 1);
            }

            if (rest.isEmpty()) {
                switch (method) {
                    case "GET" -> listStudents(ex);
                    case "POST" -> createStudent(ex);
                    default -> methodNotAllowed(ex);
                }
                return;
            }

            Integer id = parseId(rest);
            if (id == null) {
                sendError(ex, 400, "Invalid student id");
                return;
            }
            switch (method) {
                case "GET" -> getStudent(ex, id);
                case "PUT" -> updateStudent(ex, id);
                case "DELETE" -> deleteStudent(ex, id);
                default -> methodNotAllowed(ex);
            }
        } catch (SQLException e) {
            handleSqlError(ex, e);
        } catch (RuntimeException e) {
            e.printStackTrace();
            sendError(ex, 500, "Unexpected server error");
        } finally {
            ex.close();
        }
    }

    // ---- operations ---------------------------------------------------------

    private void listStudents(HttpExchange ex) throws IOException, SQLException {
        sendJson(ex, 200, dao.findAll());
    }

    private void getStudent(HttpExchange ex, int id) throws IOException, SQLException {
        Optional<Student> student = dao.findById(id);
        if (student.isPresent()) {
            sendJson(ex, 200, student.get());
        } else {
            sendError(ex, 404, "Student not found");
        }
    }

    private void createStudent(HttpExchange ex) throws IOException, SQLException {
        Student body = readStudent(ex);
        if (body == null) {
            return;
        }
        Student saved = dao.add(body);
        sendJson(ex, 201, saved);
    }

    private void updateStudent(HttpExchange ex, int id) throws IOException, SQLException {
        Student body = readStudent(ex);
        if (body == null) {
            return;
        }
        if (dao.update(id, body)) {
            body.setId(id);
            sendJson(ex, 200, body);
        } else {
            sendError(ex, 404, "Student not found");
        }
    }

    private void deleteStudent(HttpExchange ex, int id) throws IOException, SQLException {
        if (dao.delete(id)) {
            ex.sendResponseHeaders(204, -1);
        } else {
            sendError(ex, 404, "Student not found");
        }
    }

    // ---- helpers ------------------------------------------------------------

    /** Parses and validates the request body; on failure sends the error and returns null. */
    private Student readStudent(HttpExchange ex) throws IOException {
        Student student;
        try (InputStream in = ex.getRequestBody()) {
            String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            student = gson.fromJson(json, Student.class);
        } catch (JsonSyntaxException e) {
            sendError(ex, 400, "Request body is not valid JSON");
            return null;
        }
        if (student == null) {
            sendError(ex, 400, "Request body is required");
            return null;
        }
        Map<String, String> errors = StudentValidator.validate(student);
        if (!errors.isEmpty()) {
            sendJson(ex, 400, Map.of("message", "Validation failed", "errors", errors));
            return null;
        }
        return student;
    }

    private void handleSqlError(HttpExchange ex, SQLException e) throws IOException {
        if (e instanceof SQLIntegrityConstraintViolationException
                || e.getErrorCode() == MYSQL_DUPLICATE_ENTRY) {
            sendJson(ex, 409, Map.of(
                    "message", "Validation failed",
                    "errors", Map.of("email", "A student with this email already exists")));
        } else {
            e.printStackTrace();
            sendError(ex, 500, "Database error. Is MySQL running and configured?");
        }
    }

    private Integer parseId(String rest) {
        if (!rest.startsWith("/")) {
            return null;
        }
        try {
            return Integer.parseInt(rest.substring(1));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void methodNotAllowed(HttpExchange ex) throws IOException {
        sendError(ex, 405, "Method not allowed");
    }

    private void sendError(HttpExchange ex, int status, String message) throws IOException {
        sendJson(ex, status, Map.of("message", message));
    }

    private void sendJson(HttpExchange ex, int status, Object payload) throws IOException {
        byte[] bytes = gson.toJson(payload).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }

    private void addCorsHeaders(HttpExchange ex) {
        var headers = ex.getResponseHeaders();
        headers.set("Access-Control-Allow-Origin", "*");
        headers.set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        headers.set("Access-Control-Allow-Headers", "Content-Type");
    }
}
