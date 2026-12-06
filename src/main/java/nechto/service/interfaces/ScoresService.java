package nechto.service.interfaces;

import nechto.dto.ScoresDto;
import nechto.entity.Scores;
import nechto.enums.Status;

import java.util.List;

public interface ScoresService {
    Scores findByUserIdAndGameId(long userId, long gameId);

    List<Scores> findAllByGameId(long gameId);

    void addStatus(Status status, Long userId, Long gameId);

    void deleteStatus(Status status, Long userId, Long gameId);

    List<ScoresDto> countAndSaveAll(Long gameId);

    void deleteAllStatuses(Scores scores);

    void deleteById(Long id);

//    int deleteScoresById(Long id);

    int deleteByUserIdAndGameId(Long userId, Long gameId);

    List<Scores> findAllByGameIds(List<Long> gameIds);
}
