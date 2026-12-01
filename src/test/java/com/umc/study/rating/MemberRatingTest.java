package com.umc.study.rating;

import com.umc.study.common.ApiExceptionHandler;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MemberRatingTest {
    @Test
    void publicRatingsReturnListEmptyListAndMissingMember() throws Exception {
        var repo = mock(RatingRepository.class);
        when(repo.memberExists(1)).thenReturn(true);
        when(repo.findAllByMemberId(1)).thenReturn(List.of(new RatingResponse(3, 1, 7, 5, "good")), List.of());
        var mvc = MockMvcBuilders.standaloneSetup(new MemberRatingController(new RatingService(repo)))
            .setControllerAdvice(new ApiExceptionHandler(), new RatingExceptionHandler()).build();
        mvc.perform(get("/members/1/ratings")).andExpect(status().isOk())
            .andExpect(jsonPath("$.result[0].movieId").value(7));
        mvc.perform(get("/members/1/ratings")).andExpect(status().isOk()).andExpect(jsonPath("$.result").isEmpty());
        mvc.perform(get("/members/999/ratings")).andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("MEMBER404_1"));
        mvc.perform(get("/members/invalid/ratings")).andExpect(status().isBadRequest());
    }
}
