package com.Practice_Projects.models;

public class Task {

    private Long id;
    private Long courseId;
    private String title;


    //Constructor for new task before insert
    public Task(Long courseId, String title){
        this(null ,courseId,title);
    }

    //Constructor for existing task from DB
    public Task(Long id, Long courseId, String title){
        this.id = id;
        this.courseId = courseId;
        this.title = title;
    }

    public Long getId(){
        return id;
    }
    public void setId(Long id){
        this.id = id;
    }
    public Long getCourseId(){
        return courseId;
    }
    public void setCourseId(Long courseId){
        this.courseId = courseId;
    }
    public String getTitle(){
        return title;
    }
    public void setTitle(String title){
        this.title = title;
    }

    @Override
    public String toString() {
        return "Task{id=" + id +
                ", courseId='" + courseId +
                ", title='" + title + '\'' +
                '}';
    }

}
