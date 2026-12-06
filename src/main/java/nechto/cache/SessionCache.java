package nechto.cache;

import nechto.dto.SessionDto;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

//создается в момент создания игры, т.е для для каждой игры свой
//dannie za poslednyy scores
@Component
public class SessionCache {
    private final Map<Long, SessionDto> map = new ConcurrentHashMap<>();

    public void put(long tableId) {
        map.put(tableId, new SessionDto());
    }

    public SessionDto get(long adminId) {
        SessionDto sessionDto = map.get(adminId);
        if (sessionDto == null) {
            throw new RuntimeException("Игра не зарегестрирована. Создайте игру!");
        }
        return sessionDto;
    }

    public void clear() {
        map.clear();
    }
}
