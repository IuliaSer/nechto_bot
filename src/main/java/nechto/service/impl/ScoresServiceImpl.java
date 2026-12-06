package nechto.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import nechto.dto.ScoresDto;
import nechto.entity.Scores;
import nechto.enums.Status;
import nechto.exception.EntityNotFoundException;
import nechto.mappers.ScoresMapper;
import nechto.repository.ScoresRepository;
import nechto.service.interfaces.ScoresService;
import nechto.status.StatusProcessor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ScoresServiceImpl implements ScoresService {
    private final ScoresRepository scoresRepository;
    private final ScoresMapper scoresMapper;
    private final StatusProcessor statusProcessor;

    @Override
    public Scores findByUserIdAndGameId(long userId, long gameId) {
        return scoresRepository.findByUserIdAndGameId(userId, gameId)
                .orElseThrow(() -> new EntityNotFoundException("Для введенного пользователя отсутствуют очки"));
    }

    @Override
    public List<Scores> findAllByGameId(long gameId) {
        return scoresRepository.findAllByGameId(gameId);
    }

    @Override
    public void addStatus(Status status, Long userId, Long gameId) {
        Scores scores = this.findByUserIdAndGameId(userId, gameId);
        List<Status> statuses = scores.getStatuses();
        statuses.add(status);
        scoresRepository.save(scores);
    }

    @Override
    public void deleteStatus(Status status, Long userId, Long gameId) {
        Scores scores = this.findByUserIdAndGameId(userId, gameId);
        List<Status> statuses = scores.getStatuses();
        statuses.remove(status);
        scoresRepository.save(scores);
    }

    @Override
    public List<ScoresDto> countAndSaveAll(Long gameId) { //убрать return value
        List<Scores> scoresList = scoresRepository.findAllByGameId(gameId);

        for (Scores scores : scoresList) {
            List<Status> statuses = scores.getStatuses();
            float results = 0;

            for (Status status : statuses) {
                results += statusProcessor.processStatus(statuses, scoresList, status);
            }
            scores.setScores(results);
            scoresRepository.save(scores);
        }
        return scoresMapper.convertToListResponseScoresDto(scoresList);
    }

    @Override
    public void deleteAllStatuses(Scores scores) {
        scores.getStatuses().clear();
        scoresRepository.save(scores);
    }

    @Override
    public void deleteById(Long id) {
        scoresRepository.deleteById(id);
    }

//    @Override
//    public int deleteScoresById(Long id) {
//        return scoresRepository.deleteScoreById(id);
//    }

    @Override
    public int  deleteByUserIdAndGameId(Long userId, Long gameId) {
        return scoresRepository.deleteByUser_IdAndGame_Id(userId, gameId);
    }

    @Override
    public List<Scores> findAllByGameIds(List<Long> gameIds) {
        return scoresRepository.findAllByGameIds(gameIds);
    }

}
