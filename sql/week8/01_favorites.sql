USE umc11th;

CREATE TABLE IF NOT EXISTS favorite (
    favorite_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    member_id BIGINT NOT NULL,
    movie_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_favorite_member FOREIGN KEY (member_id) REFERENCES member(member_id),
    CONSTRAINT uk_favorite_member_movie UNIQUE (member_id, movie_id)
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4;
