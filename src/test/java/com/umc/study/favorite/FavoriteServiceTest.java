package com.umc.study.favorite;

import com.umc.study.common.ApiException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class FavoriteServiceTest {
    @Test
    void databaseDuplicateIsConvertedToFavorite409() {
        var repo = mock(FavoriteRepository.class);
        when(repo.memberExists(1)).thenReturn(true);
        doThrow(new DuplicateKeyException("duplicate")).when(repo).insert(1, 550);
        assertThatThrownBy(() -> new FavoriteService(repo).create(1, new CreateFavoriteRequest(550L)))
            .isInstanceOfSatisfying(ApiException.class, e -> {
                assertThat(e.status().value()).isEqualTo(409);
                assertThat(e.code()).isEqualTo("FAVORITE409_1");
            });
        verify(repo, never()).find(anyLong(), anyLong());
    }
}
