package com.Practice_Projects.DAO;

import com.Practice_Projects.models.Course;

import java.util.List;
import java.util.Optional;


public interface CourseDAO {

    long create(Course course);
    Optional<Course> getById(long id);
    Optional<Course> getByCode(String code);
    List<Course> getAll();
    boolean update(Course course);
    boolean deleteById(long id);


}
