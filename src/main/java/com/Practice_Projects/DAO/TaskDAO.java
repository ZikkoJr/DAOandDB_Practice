package com.Practice_Projects.DAO;

import com.Practice_Projects.models.Task;

import java.util.List;
import java.util.Optional;

public interface TaskDAO {

    long create(Task task);
    Optional<Task> getById(Long id);
    List<Task> getAll();
    boolean update(Task task);
    boolean deleteById(Long id);
    List<Task> getByCourseId(Long courseId);
}
