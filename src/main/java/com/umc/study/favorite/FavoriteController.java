package com.umc.study.favorite;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import com.umc.study.auth.AuthInterceptor;
import com.umc.study.common.ApiResponse;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/favorites")
@RequiredArgsConstructor
public class FavoriteController {
    private final FavoriteService service;

    @Operation(summary = "즐겨찾기 등록", description = "토큰 필요. movieId만 전달합니다.")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "COMMON201: 등록 성공"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "INVALID_INPUT: 입력 오류"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "FAVORITE409_1: 중복 등록"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "MEMBER404_1: 회원 없음"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "AUTH401_2: 토큰 없음 / AUTH401_3: 유효하지 않은 토큰 / AUTH401_4: 만료")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<FavoriteResponse> create(@Parameter(hidden = true) @RequestAttribute(AuthInterceptor.MEMBER_ID) long memberId,
            @Valid @RequestBody CreateFavoriteRequest request) {
        return new ApiResponse<>(true, "COMMON201", "즐겨찾기를 등록했습니다.", service.create(memberId, request));
    }

    @Operation(summary = "내 즐겨찾기 조회", description = "토큰 필요. 최신 등록순이며 미등록 시 빈 배열입니다.")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "COMMON200: 목록 또는 빈 배열"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "AUTH401_2: 토큰 없음 / AUTH401_3: 유효하지 않은 토큰 / AUTH401_4: 만료")
    })
    @GetMapping
    public ApiResponse<List<FavoriteResponse>> findAll(@Parameter(hidden = true) @RequestAttribute(AuthInterceptor.MEMBER_ID) long memberId) {
        return new ApiResponse<>(true, "COMMON200", "내 즐겨찾기 목록을 조회했습니다.", service.findAll(memberId));
    }

    @Operation(summary = "즐겨찾기 여부 조회", description = "토큰 필요. 미등록 영화는 isFavorite false입니다.")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "COMMON200: isFavorite true 또는 false"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "INVALID_INPUT: 입력 오류"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "AUTH401_2: 토큰 없음 / AUTH401_3: 유효하지 않은 토큰 / AUTH401_4: 만료")
    })
    @GetMapping("/{movieId}")
    public ApiResponse<FavoriteStatusResponse> status(@Parameter(hidden = true) @RequestAttribute(AuthInterceptor.MEMBER_ID) long memberId,
            @PathVariable long movieId) {
        return new ApiResponse<>(true, "COMMON200", "즐겨찾기 여부를 조회했습니다.", service.status(memberId, movieId));
    }

    @Operation(summary = "즐겨찾기 해제", description = "토큰 필요. 본인의 즐겨찾기를 해제합니다.")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "COMMON200: 해제 성공, result null"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "INVALID_INPUT: 입력 오류"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "FAVORITE404_1: 즐겨찾기 없음"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "AUTH401_2: 토큰 없음 / AUTH401_3: 유효하지 않은 토큰 / AUTH401_4: 만료")
    })
    @DeleteMapping("/{movieId}")
    public ApiResponse<Void> delete(@Parameter(hidden = true) @RequestAttribute(AuthInterceptor.MEMBER_ID) long memberId,
            @PathVariable long movieId) {
        service.delete(memberId, movieId);
        return new ApiResponse<>(true, "COMMON200", "즐겨찾기를 해제했습니다.", null);
    }
}
