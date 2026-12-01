package com.umc.study.favorite;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateFavoriteRequest(@NotNull @Positive Long movieId) {}
