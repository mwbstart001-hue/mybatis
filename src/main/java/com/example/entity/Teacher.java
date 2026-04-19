package com.example.entity;

/**
 * 教师实体类
 * 包含教师基本信息及所属部门
 */
public class Teacher {

    private Integer id;
    private String name;
    private Integer age;
    private Integer deptId;

    public Teacher() {
    }

    public Teacher(String name, Integer age, Integer deptId) {
        this.name = name;
        this.age = age;
        this.deptId = deptId;
    }

    public Teacher(Integer id, String name, Integer age, Integer deptId) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.deptId = deptId;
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

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public Integer getDeptId() {
        return deptId;
    }

    public void setDeptId(Integer deptId) {
        this.deptId = deptId;
    }

    @Override
    public String toString() {
        return "Teacher{id=" + id + ", name='" + name + "', age=" + age + ", deptId=" + deptId + "}";
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Integer id;
        private String name;
        private Integer age;
        private Integer deptId;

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

        public Builder age(Integer age) {
            this.age = age;
            return this;
        }

        public Builder deptId(Integer deptId) {
            this.deptId = deptId;
            return this;
        }

        public Teacher build() {
            return new Teacher(id, name, age, deptId);
        }
    }
}
