package com.studentrecords.dao;

import com.studentrecords.db.Database;
import com.studentrecords.model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** All JDBC access to the {@code students} table (the CRUD operations). */
public class StudentDao {

    private static final String INSERT =
            "INSERT INTO students (name, email, age, course) VALUES (?, ?, ?, ?)";
    private static final String SELECT_ALL =
            "SELECT id, name, email, age, course FROM students ORDER BY id";
    private static final String SELECT_ONE =
            "SELECT id, name, email, age, course FROM students WHERE id = ?";
    private static final String UPDATE =
            "UPDATE students SET name = ?, email = ?, age = ?, course = ? WHERE id = ?";
    private static final String DELETE =
            "DELETE FROM students WHERE id = ?";

    /** Add a student. Returns the same student with its generated id filled in. */
    public Student add(Student student) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, student.getName());
            ps.setString(2, student.getEmail());
            ps.setInt(3, student.getAge());
            ps.setString(4, student.getCourse());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    student.setId(keys.getInt(1));
                }
            }
            return student;
        }
    }

    /** View all students. */
    public List<Student> findAll() throws SQLException {
        List<Student> students = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                students.add(map(rs));
            }
        }
        return students;
    }

    /** View one student by primary key. */
    public Optional<Student> findById(int id) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ONE)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    /** Update a student. Returns false if no row has that id. */
    public boolean update(int id, Student student) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, student.getName());
            ps.setString(2, student.getEmail());
            ps.setInt(3, student.getAge());
            ps.setString(4, student.getCourse());
            ps.setInt(5, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** Delete a student. Returns false if no row has that id. */
    public boolean delete(int id) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Student map(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getInt("age"),
                rs.getString("course"));
    }
}
