CREATE DATABASE campus_placement_db;
USE campus_placement_db;

CREATE TABLE students (
    student_id INT PRIMARY KEY AUTO_INCREMENT,
    student_name VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL
);

CREATE TABLE student_semester_marks (
    student_id INT NOT NULL,
    semester_no INT NOT NULL,
    percentage DECIMAL(5,2) NOT NULL,

    PRIMARY KEY (student_id, semester_no),

    FOREIGN KEY (student_id)
    REFERENCES students(student_id),

    CHECK (semester_no BETWEEN 1 AND 6),
    CHECK (percentage BETWEEN 0 AND 100)
);

CREATE TABLE student_skills (
    student_id INT NOT NULL,
    skill_name VARCHAR(50) NOT NULL,

    PRIMARY KEY (student_id, skill_name),

    FOREIGN KEY (student_id)
    REFERENCES students(student_id)
);

CREATE TABLE jobs (
    job_id INT PRIMARY KEY AUTO_INCREMENT,
    company_name VARCHAR(100) NOT NULL,
    job_title VARCHAR(100) NOT NULL,
    min_percentage DECIMAL(5,2) NOT NULL,

    CHECK (min_percentage BETWEEN 0 AND 100)
);

CREATE TABLE job_applications (
    application_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    job_id INT NOT NULL,

    application_status VARCHAR(20)
    NOT NULL DEFAULT 'PENDING',

    FOREIGN KEY (student_id)
    REFERENCES students(student_id),

    FOREIGN KEY (job_id)
    REFERENCES jobs(job_id),

    UNIQUE (student_id, job_id),

    CHECK (
        application_status IN
        ('PENDING', 'SELECTED', 'REJECTED')
    )
);

SHOW TABLES;

SELECT * FROM students;
SELECT * FROM student_semester_marks;
SELECT * FROM student_skills;