package com.example.entity;

import java.util.List;

public class Department {
    private Integer id;
    private String name;
    private String location;
    private List<Teacher> teachers;

    public Department() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public List<Teacher> getTeachers() {
        return teachers;
    }

    public void setTeachers(List<Teacher> teachers) {
        this.teachers = teachers;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Integer id;
        private String name;
        private String location;
        private List<Teacher> teachers;

        public Builder id(Integer id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder location(String location) {
            this.location = location;
            return this;
        }

        public Builder teachers(List<Teacher> teachers) {
            this.teachers = teachers;
            return this;
        }

        public Department build() {
            Department department = new Department();
            department.setId(this.id);
            department.setName(this.name);
            department.setLocation(this.location);
            department.setTeachers(this.teachers);
            return department;
        }
    }

    @Override
    public String toString() {
        return "Department{id=" + id + ", name='" + name + "', location='" + location + 
               "', teachersCount=" + (teachers != null ? teachers.size() : 0) + "}";
    }
}
