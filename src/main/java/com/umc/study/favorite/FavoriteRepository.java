package com.umc.study.favorite;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class FavoriteRepository {
    private final JdbcTemplate jdbc;

    boolean memberExists(long memberId) {
        return Boolean.TRUE.equals(jdbc.queryForObject(
            "SELECT EXISTS(SELECT 1 FROM member WHERE member_id = ?)", Boolean.class, memberId));
    }

    void insert(long memberId, long movieId) {
        jdbc.update("INSERT INTO favorite (member_id, movie_id) VALUES (?, ?)", memberId, movieId);
    }

    FavoriteResponse find(long memberId, long movieId) {
        return jdbc.queryForObject(
            "SELECT favorite_id, movie_id, created_at FROM favorite WHERE member_id = ? AND movie_id = ?",
            (rs, row) -> new FavoriteResponse(rs.getLong("favorite_id"), rs.getLong("movie_id"),
                rs.getTimestamp("created_at").toLocalDateTime()), memberId, movieId);
    }

    List<FavoriteResponse> findAll(long memberId) {
        return jdbc.query(
            "SELECT favorite_id, movie_id, created_at FROM favorite WHERE member_id = ? ORDER BY favorite_id DESC",
            (rs, row) -> new FavoriteResponse(rs.getLong("favorite_id"), rs.getLong("movie_id"),
                rs.getTimestamp("created_at").toLocalDateTime()), memberId);
    }

    boolean exists(long memberId, long movieId) {
        return Boolean.TRUE.equals(jdbc.queryForObject(
            "SELECT EXISTS(SELECT 1 FROM favorite WHERE member_id = ? AND movie_id = ?)",
            Boolean.class, memberId, movieId));
    }

    int delete(long memberId, long movieId) {
        return jdbc.update("DELETE FROM favorite WHERE member_id = ? AND movie_id = ?", memberId, movieId);
    }
}
