package com.umc.study.rating;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import com.umc.study.auth.AuthInterceptor;
import com.umc.study.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ratings")
@RequiredArgsConstructor
public class RatingController {
    private final RatingService service;

    @Operation(summary = "평점 등록", description = "토큰 필요. 회원 ID는 토큰에서 식별합니다.")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "COMMON201: 등록 성공"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "INVALID_INPUT: 입력 오류"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "RATING409_1: 중복 평점"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "MEMBER404_1: 회원 없음"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "AUTH401_2: 토큰 없음 / AUTH401_3: 유효하지 않은 토큰 / AUTH401_4: 만료")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<RatingResponse> create(@Parameter(hidden = true) @RequestAttribute(AuthInterceptor.MEMBER_ID) long memberId,
            @Valid @RequestBody CreateRatingRequest request) {
        return new ApiResponse<>(true, "COMMON201", "평점이 등록되었습니다.", service.create(memberId, request));
    }

    @Operation(summary = "평점 수정", description = "토큰 필요. 본인의 평점만 수정합니다.")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "COMMON200: 수정 성공"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "INVALID_INPUT: 입력 오류"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "RATING403_1: 작성자 아님"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "RATING404_1: 평점 없음"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "AUTH401_2: 토큰 없음 / AUTH401_3: 유효하지 않은 토큰 / AUTH401_4: 만료")
    })
    @PatchMapping("/{ratingId}")
    public ApiResponse<RatingResponse> update(@Parameter(hidden = true) @RequestAttribute(AuthInterceptor.MEMBER_ID) long memberId, @PathVariable long ratingId,
            @Valid @RequestBody UpdateRatingRequest request) {
        return new ApiResponse<>(true, "COMMON200", "평점이 수정되었습니다.", service.update(memberId, ratingId, request));
    }

    @Operation(summary = "평점 삭제", description = "토큰 필요. 본인의 평점만 삭제합니다.")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "COMMON200: 삭제 성공, result null"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "INVALID_INPUT: 입력 오류"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "RATING403_1: 작성자 아님"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "RATING404_1: 평점 없음"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "AUTH401_2: 토큰 없음 / AUTH401_3: 유효하지 않은 토큰 / AUTH401_4: 만료")
    })
    @DeleteMapping("/{ratingId}")
    public ApiResponse<Void> delete(@Parameter(hidden = true) @RequestAttribute(AuthInterceptor.MEMBER_ID) long memberId, @PathVariable long ratingId) {
        service.delete(memberId, ratingId);
        return new ApiResponse<>(true, "COMMON200", "평점이 삭제되었습니다.", null);
    }
}
