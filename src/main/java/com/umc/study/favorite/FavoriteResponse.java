package com.umc.study.favorite;

import java.time.LocalDateTime;

public record FavoriteResponse(long favoriteId, long movieId, LocalDateTime createdAt) {}
