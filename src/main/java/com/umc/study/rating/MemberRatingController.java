package com.umc.study.rating;

import com.umc.study.common.ApiResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/members/{memberId}/ratings")
@RequiredArgsConstructor
public class MemberRatingController {
    private final RatingService service;

    @GetMapping
    public ApiResponse<List<RatingResponse>> findAll(@PathVariable long memberId) {
        return new ApiResponse<>(true, "COMMON200", "회원의 평점을 조회했습니다.", service.findAllByMemberId(memberId));
    }
}
