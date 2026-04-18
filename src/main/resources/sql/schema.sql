-- 创建数据库
CREATE DATABASE IF NOT EXISTS mybatis_demo DEFAULT CHARACTER SET utf8mb4;

USE mybatis_demo;

-- 创建 department 表
DROP TABLE IF EXISTS teacher;
DROP TABLE IF EXISTS department;

CREATE TABLE department (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    location VARCHAR(100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 创建 teacher 表
CREATE TABLE teacher (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    age INT,
    dept_id INT,
    FOREIGN KEY (dept_id) REFERENCES department(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入测试数据
INSERT INTO department (name, location) VALUES 
('计算机学院', 'A楼'),
('数学学院', 'B楼'),
('外语学院', 'C楼');

INSERT INTO teacher (name, age, dept_id) VALUES 
('张三', 35, 1),
('李四', 42, 1),
('王五', 28, 1),
('赵六', 38, 2),
('钱七', 45, 2),
('孙八', 32, 3),
('周九', 50, 3);
