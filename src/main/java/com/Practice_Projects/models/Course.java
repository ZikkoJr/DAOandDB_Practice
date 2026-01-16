package com.Practice_Projects.models;

public class Course {
    private Long id;
    private int credits;
    private String name, code;

    public Course(Long id, String code, int credits, String name) {
        this.id = id;
        this.credits = credits;
        this.code = code;
        this.name = name;
    }

    public Course(String code, int credits, String name) {
        this(null, code, credits, name);
    }

    public Long getId() {
        return id;
    }
    public void setId(long id) {
        this.id = id;
    }
    public int getCredits() {
        return credits;
    }
    public void setCredits(int credits) {
        this.credits = credits;
    }
    public String getCode(){
        return code;
    }
    public void setCode(String code){
        this.code = code;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "Course{id=" + id +
                ", code='" + code + '\'' +
                ", name='" + name + '\'' +
                ", credits=" + credits +
                '}';
    }



}
