package com.umc.study.favorite;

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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<FavoriteResponse> create(@RequestAttribute(AuthInterceptor.MEMBER_ID) long memberId,
            @Valid @RequestBody CreateFavoriteRequest request) {
        return new ApiResponse<>(true, "COMMON201", "즐겨찾기를 등록했습니다.", service.create(memberId, request));
    }

    @GetMapping
    public ApiResponse<List<FavoriteResponse>> findAll(@RequestAttribute(AuthInterceptor.MEMBER_ID) long memberId) {
        return new ApiResponse<>(true, "COMMON200", "내 즐겨찾기 목록을 조회했습니다.", service.findAll(memberId));
    }

    @GetMapping("/{movieId}")
    public ApiResponse<FavoriteStatusResponse> status(@RequestAttribute(AuthInterceptor.MEMBER_ID) long memberId,
            @PathVariable long movieId) {
        return new ApiResponse<>(true, "COMMON200", "즐겨찾기 여부를 조회했습니다.", service.status(memberId, movieId));
    }

    @DeleteMapping("/{movieId}")
    public ApiResponse<Void> delete(@RequestAttribute(AuthInterceptor.MEMBER_ID) long memberId,
            @PathVariable long movieId) {
        service.delete(memberId, movieId);
        return new ApiResponse<>(true, "COMMON200", "즐겨찾기를 해제했습니다.", null);
    }
}
