CREATE DATABASE IF NOT EXISTS sams_db;
USE sams_db;

CREATE TABLE IF NOT EXISTS User (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('Admin', 'Lecturer') NOT NULL
);

CREATE TABLE IF NOT EXISTS Course (
    course_id INT AUTO_INCREMENT PRIMARY KEY,
    course_code VARCHAR(20) UNIQUE NOT NULL,
    course_name VARCHAR(100) NOT NULL,
    description TEXT
);

CREATE TABLE IF NOT EXISTS Subject (
    subject_id INT AUTO_INCREMENT PRIMARY KEY,
    subject_code VARCHAR(20) UNIQUE NOT NULL,
    subject_name VARCHAR(100) NOT NULL,
    course_id INT NOT NULL,
    FOREIGN KEY (course_id) REFERENCES Course(course_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Student (
    student_id INT AUTO_INCREMENT PRIMARY KEY,
    registration_number VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    phone VARCHAR(20),
    course_id INT NOT NULL,
    FOREIGN KEY (course_id) REFERENCES Course(course_id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS Lecturer (
    lecturer_id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    phone VARCHAR(20),
    user_id INT,
    FOREIGN KEY (user_id) REFERENCES User(user_id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS Lecturer_Subject (
    lecturer_id INT,
    subject_id INT,
    PRIMARY KEY (lecturer_id, subject_id),
    FOREIGN KEY (lecturer_id) REFERENCES Lecturer(lecturer_id) ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES Subject(subject_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Class_Schedule (
    class_id INT AUTO_INCREMENT PRIMARY KEY,
    course_id INT NOT NULL,
    subject_id INT NOT NULL,
    lecturer_id INT NOT NULL,
    class_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    FOREIGN KEY (course_id) REFERENCES Course(course_id) ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES Subject(subject_id) ON DELETE CASCADE,
    FOREIGN KEY (lecturer_id) REFERENCES Lecturer(lecturer_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Attendance (
    attendance_id INT AUTO_INCREMENT PRIMARY KEY,
    class_id INT NOT NULL,
    student_id INT NOT NULL,
    status ENUM('PRESENT', 'ABSENT', 'LATE', 'EXCUSED') NOT NULL,
    remarks VARCHAR(255),
    FOREIGN KEY (class_id) REFERENCES Class_Schedule(class_id) ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES Student(student_id) ON DELETE CASCADE,
    UNIQUE KEY uq_attendance_class_student (class_id, student_id)
);

-- ============================================================
-- Sample Data (Sri Lankan)
-- ============================================================

-- Users
INSERT INTO User (username, password, role) VALUES 
('admin', 'admin123', 'Admin'),
('lecturer_rathnayake', 'pass123', 'Lecturer'),
('lecturer_peiris', 'pass123', 'Lecturer'),
('lecturer_wijesinghe', 'pass123', 'Lecturer');

-- Courses
INSERT INTO Course (course_code, course_name, description) VALUES 
('CS', 'Computer Science', 'BSc (Hons) in Computer Science'),
('IT', 'Information Technology', 'BSc (Hons) in Information Technology'),
('SE', 'Software Engineering', 'BSc (Hons) in Software Engineering');

-- Subjects
INSERT INTO Subject (subject_code, subject_name, course_id) VALUES 
('CS-11258', 'Programming Fundamentals', 1),
('CS-12569',  'Data Structures & Algorithms', 1),
('IT-24589', 'Computer Architecture & Operating Systems', 2),
('IT-21364',  'Database Management Systems', 2),
('SE-12456', 'Software Design & Analysis', 3),
('SE-14569', 'Web Application Development', 3);

-- Students
INSERT INTO Student (registration_number, name, email, phone, course_id) VALUES 
('CS2024001', 'Dasun Shanaka',          'dasun.s@student.ac.lk',      '0779876541', 1),
('CS2024002', 'Nipuni Hansika',         'nipuni.h@student.ac.lk',     '0719876542', 1),
('CS2024003', 'Malith Perera',          'malith.p@student.ac.lk',     '0789876543', 1),
('CS2024004', 'Ruwanthi de Silva',      'ruwanthi.d@student.ac.lk',   '0759876544', 1),
('IT2024001', 'Kamal Addaraarachchi',   'kamal.a@student.ac.lk',      '0769876545', 2),
('IT2024002', 'Nayani Fernando',        'nayani.f@student.ac.lk',     '0779876546', 2),
('IT2024003', 'Saman Kumara',           'saman.k@student.ac.lk',      '0719876547', 2),
('SE2024001', 'Kusal Mendis',           'kusal.m@student.ac.lk',      '0729876548', 3),
('SE2024002', 'Oshadi Ranasinghe',      'oshadi.r@student.ac.lk',     '0789876549', 3),
('SE2024003', 'Pathum Nissanka',        'pathum.n@student.ac.lk',     '0759876550', 3);

-- Lecturers
INSERT INTO Lecturer (employee_id, name, email, phone, user_id) VALUES 
('EMP001', 'Dr. Nuwan Rathnayake',  'n.rathnayake@university.ac.lk', '0119876541', 2),
('EMP002', 'Ms. Kasuni Peiris',     'k.peiris@university.ac.lk',     '0119876542', 3),
('EMP003', 'Mr. Asela Wijesinghe',  'a.wijesinghe@university.ac.lk', '0119876543', 4);

-- Lecturer-Subject Assignments
INSERT INTO Lecturer_Subject (lecturer_id, subject_id) VALUES 
(1, 1), -- Dr. Rathnayake -> Programming Fundamentals
(1, 2), -- Dr. Rathnayake -> Data Structures & Algorithms
(2, 3), -- Ms. Peiris  -> Computer Architecture & Operating Systems
(2, 4), -- Ms. Peiris  -> Database Management Systems
(3, 5), -- Mr. Wijesinghe -> Software Design Patterns
(3, 6); -- Mr. Wijesinghe -> Web Application Development

