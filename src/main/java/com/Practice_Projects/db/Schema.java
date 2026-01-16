package com.Practice_Projects.db;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class Schema {

    // 1) DDL: table creation (idempotent)
    private static final String CREATE_TABLE_COURSE = """
        CREATE TABLE IF NOT EXISTS course (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            code TEXT NOT NULL UNIQUE,
            name TEXT NOT NULL,
            credits INTEGER NOT NULL CHECK (credits >= 0)
        );
        """;

    // 2) Optional seed data (idempotent because code is UNIQUE + OR IGNORE)
    private static final String SEED_1 = """
        INSERT OR IGNORE INTO course(code, name, credits)
        VALUES ('ITEC3210', 'Example Course 1', 3);
        """;

    private static final String SEED_2 = """
        INSERT OR IGNORE INTO course(code, name, credits)
        VALUES ('ITEC2610', 'Example Course 2', 3);
        """;

    private static final String CREATE_TABLE_TASK = """
            CREATE TABLE IF NOT EXISTS task (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            course_id INTEGER NOT NULL,
            title TEXT NOT NULL CHECK(length(title) > 0),
            FOREIGN KEY(course_id) REFERENCES course(id) ON DELETE CASCADE
                                            );
            """;

    private static final String Seed_task1 = """
        INSERT OR IGNORE INTO task(course_id, title)
        VALUES (1, 'Test Task 1');
    """;

    // Call this once at startup
    public static void init() {
        // IMPORTANT: try-with-resources auto closes everything
        try (Connection conn = new ConnectDB().getConnection();
             Statement st = conn.createStatement()) {

            // Good habit (matters later when you add foreign keys)
            st.execute("PRAGMA foreign_keys = ON;");

            // Create table(s)
            st.executeUpdate(CREATE_TABLE_COURSE);
            st.executeUpdate(CREATE_TABLE_TASK);

            // Optional: seed rows (safe to run multiple times)
            st.executeUpdate(SEED_1);
            st.executeUpdate(SEED_2);
            st.executeUpdate(Seed_task1);


            System.out.println("Schema initialized.");
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize schema", e);
        }
    }
}
