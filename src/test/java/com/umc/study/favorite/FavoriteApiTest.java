package com.umc.study.favorite;

import com.umc.study.auth.AuthInterceptor;
import com.umc.study.auth.JwtUtil;
import com.umc.study.common.ApiExceptionHandler;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class FavoriteApiTest {
    @Test
    void favoritesUseTokenOwnerAndHandleDuplicatesEmptyStateAndDeletion() throws Exception {
        var repo = mock(FavoriteRepository.class);
        var jwt = new JwtUtil("test-only-signing-key-0123456789abcdef", 3600);
        var token = "Bearer " + jwt.createAccessToken(1, "a@example.com");
        var mvc = MockMvcBuilders.standaloneSetup(new FavoriteController(new FavoriteService(repo)))
            .addMappedInterceptors(new String[]{"/favorites", "/favorites/**"}, new AuthInterceptor(jwt))
            .setControllerAdvice(new ApiExceptionHandler(), new FavoriteExceptionHandler()).build();
        mvc.perform(post("/favorites").contentType("application/json").content("{\"movieId\":7}"))
            .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("AUTH401_2"));
        verifyNoInteractions(repo);
        when(repo.memberExists(1)).thenReturn(true);
        when(repo.find(1, 7)).thenReturn(new FavoriteResponse(3, 7, LocalDateTime.of(2026, 1, 1, 0, 0)));
        doNothing().doThrow(new DuplicateKeyException("duplicate")).when(repo).insert(1, 7);
        for (int i = 0; i < 2; i++) {
            var response = mvc.perform(post("/favorites").header("Authorization", token)
                .contentType("application/json").content("{\"movieId\":7,\"memberId\":99}"));
            if (i == 0) response.andExpect(status().isCreated()).andExpect(jsonPath("$.result.movieId").value(7));
            else response.andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("FAVORITE409_1"));
        }
        when(repo.findAll(1)).thenReturn(List.of());
        mvc.perform(get("/favorites").header("Authorization", token)).andExpect(status().isOk())
            .andExpect(jsonPath("$.result").isEmpty());
        when(repo.exists(1, 7)).thenReturn(true, false);
        mvc.perform(get("/favorites/7").header("Authorization", token)).andExpect(status().isOk())
            .andExpect(jsonPath("$.result.isFavorite").value(true));
        when(repo.delete(1, 7)).thenReturn(1, 0);
        mvc.perform(delete("/favorites/7").header("Authorization", token)).andExpect(status().isOk());
        mvc.perform(get("/favorites/7").header("Authorization", token)).andExpect(status().isOk())
            .andExpect(jsonPath("$.result.isFavorite").value(false));
        mvc.perform(delete("/favorites/7").header("Authorization", token)).andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("FAVORITE404_1"));
        mvc.perform(post("/favorites").header("Authorization", token).contentType("application/json")
            .content("{\"movieId\":0}")).andExpect(status().isBadRequest());
        verify(repo, never()).insert(eq(99L), anyLong());
    }
}
