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

-- 创建 course 表（课程表）
-- 课程与教师是多对多关系：一门课程可以由多个教师教授，一个教师可以教授多门课程
DROP TABLE IF EXISTS teacher_course;
DROP TABLE IF EXISTS course;

CREATE TABLE course (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT '课程名称',
    credit INT COMMENT '学分',
    hours INT COMMENT '课时',
    dept_id INT COMMENT '所属部门ID',
    FOREIGN KEY (dept_id) REFERENCES department(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';

-- 创建 teacher_course 关联表（教师-课程多对多关联）
-- 记录教师教授课程的学期信息
CREATE TABLE teacher_course (
    id INT PRIMARY KEY AUTO_INCREMENT,
    teacher_id INT NOT NULL COMMENT '教师ID',
    course_id INT NOT NULL COMMENT '课程ID',
    semester VARCHAR(50) COMMENT '学期，如：2024-2025-1',
    school_year VARCHAR(20) COMMENT '学年，如：2024-2025',
    class_hours INT COMMENT '授课课时',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (teacher_id) REFERENCES teacher(id),
    FOREIGN KEY (course_id) REFERENCES course(id),
    UNIQUE KEY uk_teacher_course_semester (teacher_id, course_id, semester)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师-课程关联表';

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

-- 插入课程数据
INSERT INTO course (name, credit, hours, dept_id) VALUES 
('高等数学', 4, 64, 2),
('线性代数', 3, 48, 2),
('Java程序设计', 4, 64, 1),
('数据库原理', 3, 48, 1),
('计算机网络', 3, 48, 1),
('大学英语', 4, 64, 3),
('英语口语', 2, 32, 3),
('数据结构', 3, 48, 1);

-- 插入教师-课程关联数据（多对多）
-- 张三（计算机学院）教授：Java程序设计、数据库原理
INSERT INTO teacher_course (teacher_id, course_id, semester, school_year, class_hours) VALUES 
(1, 3, '2024-2025-1', '2024-2025', 64),
(1, 4, '2024-2025-2', '2024-2025', 48);

-- 李四（计算机学院）教授：数据库原理、计算机网络
INSERT INTO teacher_course (teacher_id, course_id, semester, school_year, class_hours) VALUES 
(2, 4, '2024-2025-1', '2024-2025', 48),
(2, 5, '2024-2025-2', '2024-2025', 48);

-- 王五（计算机学院）教授：数据结构、Java程序设计
INSERT INTO teacher_course (teacher_id, course_id, semester, school_year, class_hours) VALUES 
(3, 8, '2024-2025-1', '2024-2025', 48),
(3, 3, '2024-2025-2', '2024-2025', 64);

-- 赵六（数学学院）教授：高等数学、线性代数
INSERT INTO teacher_course (teacher_id, course_id, semester, school_year, class_hours) VALUES 
(4, 1, '2024-2025-1', '2024-2025', 64),
(4, 2, '2024-2025-2', '2024-2025', 48);

-- 钱七（数学学院）教授：高等数学
INSERT INTO teacher_course (teacher_id, course_id, semester, school_year, class_hours) VALUES 
(5, 1, '2024-2025-2', '2024-2025', 64);

-- 孙八（外语学院）教授：大学英语
INSERT INTO teacher_course (teacher_id, course_id, semester, school_year, class_hours) VALUES 
(6, 6, '2024-2025-1', '2024-2025', 64);

-- 周九（外语学院）教授：大学英语、英语口语
INSERT INTO teacher_course (teacher_id, course_id, semester, school_year, class_hours) VALUES 
(7, 6, '2024-2025-2', '2024-2025', 64),
(7, 7, '2024-2025-1', '2024-2025', 32);
