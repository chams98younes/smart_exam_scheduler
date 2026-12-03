-- ============================================================
--  Smart Exam Scheduler - schema MySQL 8 + jeu de donnees de test
--  Usage :  mysql -u root -p < sql/schema.sql
-- ============================================================
DROP DATABASE IF EXISTS exam_scheduler;
CREATE DATABASE exam_scheduler CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE exam_scheduler;

CREATE TABLE room (
    id        BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name      VARCHAR(50)  NOT NULL UNIQUE,
    capacity  INT          NOT NULL,
    CONSTRAINT chk_room_capacity CHECK (capacity > 0)
) ENGINE=InnoDB;

CREATE TABLE teacher (
    id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    first_name  VARCHAR(60)  NOT NULL,
    last_name   VARCHAR(60)  NOT NULL,
    email       VARCHAR(120) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE student_group (
    id    BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name  VARCHAR(30) NOT NULL UNIQUE,
    size  INT         NOT NULL,
    CONSTRAINT chk_group_size CHECK (size > 0)
) ENGINE=InnoDB;

CREATE TABLE subject (
    id    BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    code  VARCHAR(20)  NOT NULL UNIQUE,
    name  VARCHAR(120) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE exam_session (
    id          BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    exam_date   DATE   NOT NULL,
    start_time  TIME   NOT NULL,
    end_time    TIME   NOT NULL,
    room_id     BIGINT NOT NULL,
    teacher_id  BIGINT NOT NULL,
    group_id    BIGINT NOT NULL,
    subject_id  BIGINT NOT NULL,
    CONSTRAINT chk_session_time CHECK (start_time < end_time),
    CONSTRAINT fk_session_room    FOREIGN KEY (room_id)    REFERENCES room(id),
    CONSTRAINT fk_session_teacher FOREIGN KEY (teacher_id) REFERENCES teacher(id),
    CONSTRAINT fk_session_group   FOREIGN KEY (group_id)   REFERENCES student_group(id),
    CONSTRAINT fk_session_subject FOREIGN KEY (subject_id) REFERENCES subject(id)
) ENGINE=InnoDB;

CREATE INDEX idx_session_date ON exam_session(exam_date);

-- ------------------------- donnees de test -------------------------
INSERT INTO room (name, capacity) VALUES
 ('Amphi A', 200), ('Amphi B', 150), ('Salle 101', 40), ('Salle 102', 40), ('Salle Info 1', 30);

INSERT INTO teacher (first_name, last_name, email) VALUES
 ('Corinne Amel', 'Zayani', 'amel.zayani@fss.tn'),
 ('Hela',  'Hakim',   'hela.hakim@fss.tn'),
 ('Nader', 'Benhmed', 'nader.benhmed@fss.tn'),
 ('Sami',  'Trabelsi','sami.trabelsi@fss.tn'),
 ('Ines',  'Mekki',   'ines.mekki@fss.tn');

INSERT INTO student_group (name, size) VALUES
 ('LSI3', 35), ('LSI2', 38), ('LSI1', 120), ('LCS3', 28);

INSERT INTO subject (code, name) VALUES
 ('SOA',  'Architecture SOA et services web'),
 ('BDD',  'Bases de donnees avancees'),
 ('JAVA', 'Programmation Java'),
 ('RES',  'Reseaux informatiques'),
 ('MATH', 'Mathematiques pour l''informatique');

INSERT INTO exam_session (exam_date, start_time, end_time, room_id, teacher_id, group_id, subject_id) VALUES
 ('2027-01-15', '09:00:00', '11:00:00', 3, 2, 1, 1),
 ('2027-01-15', '09:00:00', '11:00:00', 4, 3, 2, 2),
 ('2027-01-15', '14:00:00', '16:00:00', 1, 4, 3, 5),
 ('2027-01-16', '09:00:00', '11:00:00', 3, 1, 1, 3),
 ('2027-01-17', '10:00:00', '12:00:00', 5, 5, 4, 4);
