package com.umc.study.rating;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import com.umc.study.common.ApiResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/members/{memberId}/ratings")
@RequiredArgsConstructor
public class MemberRatingController {
    private final RatingService service;

    @Operation(summary = "유저별 평점 조회", description = "토큰 불필요. 최신 등록순으로 조회하며 평점이 없으면 빈 배열입니다.")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "COMMON200: 목록 또는 빈 배열"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "INVALID_INPUT: 입력 오류"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "MEMBER404_1: 회원 없음")
    })
    @GetMapping
    public ApiResponse<List<RatingResponse>> findAll(@PathVariable long memberId) {
        return new ApiResponse<>(true, "COMMON200", "회원의 평점을 조회했습니다.", service.findAllByMemberId(memberId));
    }
}
