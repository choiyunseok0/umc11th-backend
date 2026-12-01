-- 새 RDS movie_db에 적용하는 초기 스키마입니다. 기존 테이블 변경용이 아닙니다.
-- 실행: mysql [접속 옵션] movie_db < sql/week10/01_schema.sql
USE movie_db;

CREATE TABLE IF NOT EXISTS member (
    member_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(254) NOT NULL UNIQUE,
    nickname VARCHAR(12) NOT NULL UNIQUE,
    password_hash VARCHAR(60) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS rating (
    rating_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    member_id BIGINT NOT NULL,
    movie_id BIGINT NOT NULL,
    score INT NOT NULL,
    comment VARCHAR(500),
    CONSTRAINT fk_rating_member FOREIGN KEY (member_id) REFERENCES member(member_id),
    CONSTRAINT uk_rating_member_movie UNIQUE (member_id, movie_id),
    CONSTRAINT ck_rating_score CHECK (score BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS favorite (
    favorite_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    member_id BIGINT NOT NULL,
    movie_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_favorite_member FOREIGN KEY (member_id) REFERENCES member(member_id),
    CONSTRAINT uk_favorite_member_movie UNIQUE (member_id, movie_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
