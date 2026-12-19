package com.studentrecords.util;

import com.studentrecords.model.Student;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/** Server-side validation. The React form applies the same rules. */
public final class StudentValidator {

    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private StudentValidator() {
    }

    /** Trims text fields in place, then returns field -> message (empty map when valid). */
    public static Map<String, String> validate(Student s) {
        Map<String, String> errors = new LinkedHashMap<>();

        s.setName(trim(s.getName()));
        s.setEmail(trim(s.getEmail()));
        s.setCourse(trim(s.getCourse()));

        if (s.getName().isEmpty()) {
            errors.put("name", "Name is required");
        } else if (s.getName().length() < 2 || s.getName().length() > 100) {
            errors.put("name", "Name must be 2 to 100 characters");
        }

        if (s.getEmail().isEmpty()) {
            errors.put("email", "Email is required");
        } else if (s.getEmail().length() > 150 || !EMAIL.matcher(s.getEmail()).matches()) {
            errors.put("email", "Enter a valid email address");
        }

        if (s.getAge() == null) {
            errors.put("age", "Age is required");
        } else if (s.getAge() < 15 || s.getAge() > 100) {
            errors.put("age", "Age must be between 15 and 100");
        }

        if (s.getCourse().isEmpty()) {
            errors.put("course", "Course is required");
        } else if (s.getCourse().length() > 100) {
            errors.put("course", "Course must be at most 100 characters");
        }

        return errors;
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
