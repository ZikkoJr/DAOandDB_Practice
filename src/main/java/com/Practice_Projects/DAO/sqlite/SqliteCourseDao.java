package com.Practice_Projects.DAO.sqlite;

import com.Practice_Projects.DAO.CourseDAO;
import com.Practice_Projects.db.ConnectDB;
import com.Practice_Projects.models.Course;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteCourseDao implements CourseDAO {

    // Field: DB connection helper
    private final ConnectDB db;

    // Constructor
    public SqliteCourseDao() {
        this.db = new ConnectDB();
    }

    @Override
    public long create(Course course) {
        String sql = "INSERT INTO course(code, name, credits) VALUES (?, ?, ?)";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, course.getCode());
            ps.setString(2, course.getName());
            ps.setInt(3, course.getCredits());

            int rows = ps.executeUpdate();
            if (rows != 1) throw new SQLException("Insert failed, rows affected: " + rows);

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    course.setId(id);   // update the object in memory
                    return id;
                }
            }

            throw new SQLException("Insert succeeded but no generated key returned.");

        } catch (SQLException e) {
            throw new RuntimeException("Failed to create course: " + course, e);
        }
    }

    @Override
    public Optional<Course> getById(long id) {
        String sql = "SELECT id, code, name, credits FROM course WHERE id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
                return null; // (later you can switch to Optional)
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to get course by id: " + id, e);
        }
    }

    @Override
    public Optional<Course> getByCode(String code) {
        String sql = "SELECT id, code, name, credits FROM course WHERE code = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, code);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
                return null; // (later you can switch to Optional)
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to get course by code: " + code, e);
        }
    }

    @Override
    public List<Course> getAll() {
        String sql = "SELECT id, code, name, credits FROM course ORDER BY id";

        List<Course> courses = new ArrayList<>();

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                courses.add(map(rs));
            }
            return courses;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to get all courses", e);
        }
    }

    @Override
    public boolean update(Course course) {
        if (course.getId() == null) {
            throw new IllegalArgumentException("Course id is null. Can't update.");
        }

        String sql = "UPDATE course SET code = ?, name = ?, credits = ? WHERE id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, course.getCode());
            ps.setString(2, course.getName());
            ps.setInt(3, course.getCredits());
            ps.setLong(4, course.getId());

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to update course: " + course, e);
        }
    }

    @Override
    public boolean deleteById(long id) {
        String sql = "DELETE FROM course WHERE id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete course id: " + id, e);
        }
    }

    // Helper: ResultSet row -> Course object
    private Course map(ResultSet rs) throws SQLException {
        long id = rs.getLong("id");
        String code = rs.getString("code");
        String name = rs.getString("name");
        int credits = rs.getInt("credits");
        return new Course(id, code, credits, name);
    }
}
