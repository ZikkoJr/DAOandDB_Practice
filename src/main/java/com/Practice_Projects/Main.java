package com.Practice_Projects;

import com.Practice_Projects.DAO.CourseDAO;
import com.Practice_Projects.DAO.TaskDAO;
import com.Practice_Projects.DAO.sqlite.SqliteCourseDao;
import com.Practice_Projects.DAO.sqlite.SqliteTaskDao;
import com.Practice_Projects.db.Schema;
import com.Practice_Projects.models.Course;
import com.Practice_Projects.models.Task;

import java.util.List;
import java.util.Optional;

public class Main {
    public static void main(String[] args) {
/*     just course Tester
        // 1) Ensure tables exist
        Schema.init();

        // 2) Create DAO
        CourseDAO dao = new SqliteCourseDao();

        // Use a unique code every run to avoid UNIQUE constraint errors
        String uniqueCode = "ITEC 3030";

        System.out.println("=== CREATE ===");
        Course c = new Course(uniqueCode, 3,"DAO Practice Course");


        long newId = dao.create(c);
        System.out.println("Inserted ID returned: " + newId);
        System.out.println("Course after insert (should now have id): " + c);

        System.out.println("\n=== READ by ID ===");
        Optional<Course> byId = dao.getById(newId);
        System.out.println("Found: " + byId);

        System.out.println("\n=== READ by CODE ===");
        // Only if you've added getByCode to CourseDAO + implemented it
        Optional<Course> byCode = dao.getByCode(uniqueCode);
        System.out.println("Found: " + byCode);

        System.out.println("\n=== LIST ALL ===");
        List<Course> all = dao.getAll();
        all.forEach(System.out::println);

        System.out.println("\n=== UPDATE ===");
        c.setName("Updated Name");
        c.setCredits(4);
        boolean updated = dao.update(c);
        System.out.println("Updated? " + updated);
        System.out.println("After update (read back): " + dao.getById(newId));

        System.out.println("\n=== DELETE ===");
        boolean deleted = dao.deleteById(newId);
        System.out.println("Deleted? " + deleted);

        System.out.println("\n=== CONFIRM DELETE (should be null) ===");
        System.out.println(dao.getById(newId));

        System.out.println("\n=== FINAL LIST ALL ===");
        dao.getAll().forEach(System.out::println);

        System.out.println("\nDone.");
 */


        System.out.println("=== DAO TEST START ===");

        // 1) Init schema (creates tables + optional seeds)
        Schema.init();

        // 2) Create DAO instances
        CourseDAO courseDao = new SqliteCourseDao();
        TaskDAO taskDao = new SqliteTaskDao();

        // 3) Create a UNIQUE course each run (avoid UNIQUE collisions)
        String uniqueCode = "TST" + System.currentTimeMillis();
        Course course = new Course(uniqueCode, 3, "Test Course");
        long courseId = courseDao.create(course);

        System.out.println("\n--- Created Course ---");
        System.out.println("courseId=" + courseId);
        System.out.println(courseDao.getById(courseId).orElseThrow());

        // 4) Create 2 tasks for that course (FK success path)
        Task t1 = new Task(courseId, "Midterm study sesh");
        Task t2 = new Task(courseId, "Do practice problems");

        long t1Id = taskDao.create(t1);
        long t2Id = taskDao.create(t2);

        System.out.println("\n--- Created Tasks ---");
        System.out.println("t1Id=" + t1Id + " -> " + taskDao.getById(t1Id).orElseThrow());
        System.out.println("t2Id=" + t2Id + " -> " + taskDao.getById(t2Id).orElseThrow());

        // 5) Relationship query: getByCourseId
        System.out.println("\n--- getByCourseId(" + courseId + ") should show 2 tasks ---");
        List<Task> tasksForCourse = taskDao.getByCourseId(courseId);
        tasksForCourse.forEach(System.out::println);

        // 6) Prove FK enforcement: inserting task with non-existent course_id should fail
        System.out.println("\n--- FK Proof: create task with fake courseId should FAIL ---");
        try {
            Task bad = new Task(99999999L, "This should fail");
            taskDao.create(bad);
            System.out.println("ERROR: FK did NOT fail (unexpected).");
        } catch (RuntimeException ex) {
            System.out.println("Expected FK failure caught: " + ex.getMessage());
        }

        // 7) Prove cascade: delete course -> tasks should be auto-deleted
        System.out.println("\n--- CASCADE Proof: delete course, tasks should disappear ---");
        boolean deletedCourse = courseDao.deleteById(courseId);
        System.out.println("Deleted course? " + deletedCourse);

        System.out.println("\n--- getByCourseId(" + courseId + ") should show 0 tasks ---");
        List<Task> afterCascade = taskDao.getByCourseId(courseId);
        System.out.println("Tasks found: " + afterCascade.size());
        afterCascade.forEach(System.out::println);

        // Also confirm specific task ids are gone
        System.out.println("\n--- Confirm task IDs are gone ---");
        System.out.println("t1 exists? " + taskDao.getById(t1Id).isPresent());
        System.out.println("t2 exists? " + taskDao.getById(t2Id).isPresent());

        System.out.println("\n=== DAO TEST END ===");




    }
}
