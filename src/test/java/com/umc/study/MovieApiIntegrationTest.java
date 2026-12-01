package com.umc.study;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class MovieApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired ObjectMapper json;

    @BeforeEach
    void clearTestDatabase() {
        jdbc.update("DELETE FROM favorite");
        jdbc.update("DELETE FROM rating");
        jdbc.update("DELETE FROM member");
    }

    private String signUpAndLogin() throws Exception {
        mvc.perform(post("/members").contentType("application/json").content("""
            {"email":"integration@example.com","password":"Practice1!","nickname":"통합회원"}
            """)).andExpect(status().isCreated());
        var response = mvc.perform(post("/auth/login").contentType("application/json").content("""
            {"email":"integration@example.com","password":"Practice1!"}
            """)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(response).path("result").path("accessToken").asText();
    }

    @Test
    void ratingWithoutTokenReturns401AndDoesNotSave() throws Exception {
        mvc.perform(post("/ratings").contentType("application/json").content("{\"movieId\":550,\"score\":5}"))
            .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("AUTH401_2"));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM rating", Integer.class)).isZero();
    }

    @Test
    void authenticatedRatingPersistsAndDuplicateReturns409() throws Exception {
        String token = signUpAndLogin();
        mvc.perform(post("/ratings").header("Authorization", token).contentType("application/json")
            .content("{\"movieId\":550,\"score\":5,\"memberId\":999}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.result.movieId").value(550));
        Long memberId = jdbc.queryForObject("SELECT member_id FROM member", Long.class);
        assertThat(jdbc.queryForObject("SELECT member_id FROM rating", Long.class)).isEqualTo(memberId);
        mvc.perform(get("/members/" + memberId + "/ratings"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.result[0].score").value(5));
        mvc.perform(post("/ratings").header("Authorization", token).contentType("application/json")
            .content("{\"movieId\":550,\"score\":4}"))
            .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("RATING409_1"));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM rating", Integer.class)).isEqualTo(1);
    }

    @Test
    void favoriteWithoutTokenReturns401() throws Exception {
        mvc.perform(post("/favorites").contentType("application/json").content("{\"movieId\":550}"))
            .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("AUTH401_2"));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM favorite", Integer.class)).isZero();
    }

    @Test
    void favoriteRegistrationDuplicateStatusAndDeletionUseRealDatabase() throws Exception {
        String token = signUpAndLogin();
        mvc.perform(get("/favorites").header("Authorization", token)).andExpect(status().isOk())
            .andExpect(jsonPath("$.result").isEmpty());
        mvc.perform(post("/favorites").header("Authorization", token).contentType("application/json")
            .content("{\"movieId\":550}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.result.createdAt").exists());
        mvc.perform(post("/favorites").header("Authorization", token).contentType("application/json")
            .content("{\"movieId\":550}"))
            .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("FAVORITE409_1"));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM favorite", Integer.class)).isEqualTo(1);
        mvc.perform(get("/favorites").header("Authorization", token)).andExpect(status().isOk())
            .andExpect(jsonPath("$.result[0].movieId").value(550));
        mvc.perform(get("/favorites/550").header("Authorization", token)).andExpect(status().isOk())
            .andExpect(jsonPath("$.result.isFavorite").value(true));
        mvc.perform(delete("/favorites/550").header("Authorization", token)).andExpect(status().isOk());
        mvc.perform(get("/favorites/550").header("Authorization", token)).andExpect(status().isOk())
            .andExpect(jsonPath("$.result.isFavorite").value(false));
        mvc.perform(delete("/favorites/550").header("Authorization", token)).andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("FAVORITE404_1"));
    }

    @Test
    void swaggerIsPublicAndDocumentsTokenRequirementsAndFailures() throws Exception {
        mvc.perform(get("/swagger-ui.html")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
            .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
            .andExpect(jsonPath("$.paths['/favorites'].post.security[0].bearerAuth").isArray())
            .andExpect(jsonPath("$.paths['/favorites'].post.responses['409'].description").value("FAVORITE409_1: 중복 등록"))
            .andExpect(jsonPath("$.paths['/members/{memberId}/ratings'].get.summary").value("유저별 평점 조회"))
            .andExpect(jsonPath("$.paths['/auth/login'].post.security").doesNotExist());
    }
}
