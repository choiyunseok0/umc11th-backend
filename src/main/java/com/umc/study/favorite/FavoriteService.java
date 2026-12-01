package com.umc.study.favorite;

import com.umc.study.common.ApiException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FavoriteService {
    private final FavoriteRepository repository;

    @Transactional
    public FavoriteResponse create(long memberId, CreateFavoriteRequest request) {
        if (!repository.memberExists(memberId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "MEMBER404_1", "존재하지 않는 회원입니다.");
        }
        try {
            repository.insert(memberId, request.movieId());
        } catch (DuplicateKeyException error) {
            throw new ApiException(HttpStatus.CONFLICT, "FAVORITE409_1", "이미 즐겨찾기한 영화입니다.");
        }
        return repository.find(memberId, request.movieId());
    }

    public List<FavoriteResponse> findAll(long memberId) {
        return repository.findAll(memberId);
    }

    public FavoriteStatusResponse status(long memberId, long movieId) {
        return new FavoriteStatusResponse(repository.exists(memberId, movieId));
    }

    public void delete(long memberId, long movieId) {
        if (repository.delete(memberId, movieId) == 0) {
            throw new ApiException(HttpStatus.NOT_FOUND, "FAVORITE404_1", "존재하지 않는 즐겨찾기입니다.");
        }
    }
}
