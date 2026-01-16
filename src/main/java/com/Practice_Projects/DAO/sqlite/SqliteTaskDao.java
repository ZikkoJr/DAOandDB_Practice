package com.Practice_Projects.DAO.sqlite;


import com.Practice_Projects.DAO.TaskDAO;
import com.Practice_Projects.db.ConnectDB;
import com.Practice_Projects.models.Course;
import com.Practice_Projects.models.Task;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteTaskDao implements TaskDAO {

    // Field: DB connection helper
    private final ConnectDB db;

    // Constructor
    public SqliteTaskDao() {
        this.db = new ConnectDB();
    }

    @Override
    public long create(Task task) {
        String sql = "INSERT INTO task(course_id, title) VALUES (?, ?)";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, task.getCourseId());
            ps.setString(2, task.getTitle());


            int rows = ps.executeUpdate();
            if (rows != 1) throw new SQLException("Insert failed, rows affected: " + rows);

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    task.setId(id);   // update the object in memory
                    return id;
                }
            }

            throw new SQLException("Insert succeeded but no generated key returned.");

        } catch (SQLException e) {
            throw new RuntimeException("Failed to create task: " + task, e);
        }
    }

    @Override
    public Optional<Task> getById(Long id) {
        String sql = "SELECT id, course_id, title FROM task WHERE id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to get task by id: " + id, e);
        }
    }

    @Override
    public List<Task> getAll() {
        String sql = "SELECT id, course_id, title FROM task ORDER BY id";

        List<Task> tasks = new ArrayList<>();

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                tasks.add((Task) (rs));
            }
            return tasks;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to get all tasks", e);
        }
    }

    @Override
    public boolean update(Task task) {
        if (task.getId() == null) {
            throw new IllegalArgumentException("Task id is null. Can't update.");
        }

        String sql = "UPDATE task SET course_id = ?, title = ? WHERE id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, task.getCourseId());
            ps.setString(2, task.getTitle());
            ps.setLong(3, task.getId());


            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to update task: " + task, e);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        String sql = "DELETE FROM task WHERE id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete task id: " + id, e);
        }
    }

    @Override
    public List<Task> getByCourseId(Long courseId) {
        String sql = "SELECT id, course_id, title FROM task WHERE course_id = ? ORDER BY id";
        List<Task> tasks = new ArrayList<>();

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, courseId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tasks.add(map(rs));   // ✅ this is the key
                }
            }

            return tasks;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to get tasks by courseId: " + courseId, e);
        }
    }


    private Task map(ResultSet rs) throws SQLException {
        return new Task(
                rs.getLong("id"),
                rs.getLong("course_id"),
                rs.getString("title")
        );
    }



}

