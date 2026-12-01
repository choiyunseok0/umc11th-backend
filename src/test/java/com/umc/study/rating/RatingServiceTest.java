package com.umc.study.rating;

import com.umc.study.common.ApiException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class RatingServiceTest {
    @Test
    void duplicateMovieRatingReturnsRating409() {
        var repo = mock(RatingRepository.class);
        var request = new CreateRatingRequest(550L, 5, null);
        when(repo.memberExists(1)).thenReturn(true);
        when(repo.insert(1, request)).thenThrow(new DuplicateKeyException("duplicate"));
        assertThatThrownBy(() -> new RatingService(repo).create(1, request))
            .isInstanceOfSatisfying(ApiException.class, e -> {
                assertThat(e.status().value()).isEqualTo(409);
                assertThat(e.code()).isEqualTo("RATING409_1");
            });
    }

    @Test
    void otherMemberCannotUpdateRating() {
        var repo = mock(RatingRepository.class);
        when(repo.lockById(3)).thenReturn(Optional.of(new RatingResponse(3, 1, 550, 5, null)));
        assertThatThrownBy(() -> new RatingService(repo).update(2, 3, new UpdateRatingRequest(3, null)))
            .isInstanceOfSatisfying(ApiException.class, e -> {
                assertThat(e.status().value()).isEqualTo(403);
                assertThat(e.code()).isEqualTo("RATING403_1");
            });
        verify(repo, never()).update(anyLong(), any());
    }
}
