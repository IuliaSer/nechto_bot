package nechto.botstate;

import lombok.RequiredArgsConstructor;
import nechto.cache.SessionCache;
import nechto.cache.TableAdminCache;
import nechto.dto.SessionDto;
import nechto.dto.request.RequestGameDto;
import nechto.entity.Table;
import nechto.entity.User;
import nechto.service.interfaces.GameService;
import nechto.service.interfaces.TableService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static nechto.enums.BotState.CREATE_GAME;
import static nechto.utils.BotUtils.getSendMessage;

@RequiredArgsConstructor
@Component
public class CreateGame implements BotState {
    private final GameService gameService;
    private final SessionCache sessionCache;
    private final TableAdminCache tableAdminCache;
    private final TableService tableService;

    @Override
    public nechto.enums.BotState getBotState() {
        return CREATE_GAME;
    }

    @Override
    public BotApiMethod<?> process(Message message) {
        long adminId = message.getFrom().getId();
        long tableId = tableAdminCache.get(adminId);
        Table table = tableService.findById(tableId);
        RequestGameDto requestGameDto = new RequestGameDto(LocalDateTime.now(), new ArrayList<>(), table);

        long gameId = gameService.save(requestGameDto).getId();
        sessionCache.put(tableId);
        SessionDto sessionDto = sessionCache.get(adminId);
        sessionDto.setGameId(gameId);
        sessionDto.setGameIsFinished(false);
        sessionDto.setSelectedUsers(new ArrayList<>());

        //в игру добавили игроков за столом
        List<User> users = table.getCurrentUsers();
        gameService.addUsers(gameId, users);

        return getSendMessage(adminId, "Успешно создана игра");
    }
}
