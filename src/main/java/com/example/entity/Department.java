package com.example.entity;

import java.util.List;

/**
 * 部门实体类
 * 包含部门信息及下属教师列表（一对多关联）
 */
public class Department {

    private Integer id;
    private String name;
    private String location;
    private List<Teacher> teachers;

    public Department() {
    }

    public Department(String name, String location) {
        this.name = name;
        this.location = location;
    }

    public Department(Integer id, String name, String location) {
        this.id = id;
        this.name = name;
        this.location = location;
    }

    public Department(Integer id, String name, String location, List<Teacher> teachers) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.teachers = teachers;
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

    @Override
    public String toString() {
        return "Department{id=" + id + ", name='" + name + "', location='" + location + "', teachers=" + teachers + "}";
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Integer id;
        private String name;
        private String location;
        private List<Teacher> teachers;

        private Builder() {
        }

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
            return new Department(id, name, location, teachers);
        }
    }
}
