CREATE TABLE IF NOT EXISTS member (
    member_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(254) NOT NULL UNIQUE,
    nickname VARCHAR(12) NOT NULL UNIQUE,
    password_hash VARCHAR(60) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS rating (
    rating_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    member_id BIGINT NOT NULL REFERENCES member(member_id),
    movie_id BIGINT NOT NULL,
    score INT NOT NULL CHECK (score BETWEEN 1 AND 5),
    comment VARCHAR(500),
    UNIQUE (member_id, movie_id)
);
CREATE TABLE IF NOT EXISTS favorite (
    favorite_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    member_id BIGINT NOT NULL REFERENCES member(member_id),
    movie_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (member_id, movie_id)
);
