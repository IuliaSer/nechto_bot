package nechto.botstate;

import lombok.RequiredArgsConstructor;
import nechto.cache.SessionCache;
import nechto.dto.SessionDto;
import nechto.dto.UserDto;
import nechto.entity.Table;
import nechto.service.interfaces.GameService;
import nechto.service.interfaces.TableService;
import nechto.service.interfaces.UserService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;

import static nechto.utils.BotUtils.getSendMessage;

@Component
@RequiredArgsConstructor
public class AddUserByHand implements BotState {
    private final SessionCache sessionCache;
    private final TableService tableService;
    private final GameService gameService;
    private final UserService userService;

    @Override
    public nechto.enums.BotState getBotState() {
        return nechto.enums.BotState.ADD_USER_BY_HAND;
    }

    @Override
    public BotApiMethod<?> process(Message message) {
        long adminId = message.getFrom().getId();
        String messageText = message.getText();
        UserDto userDto = userService.findByUsernameOrThrow(messageText);
        SessionDto sessionDto = sessionCache.get(adminId);

        if (sessionCache.get(adminId).isGameIsFinished()) {
            return getSendMessage(adminId, "Новая игра еще не создана!");
        }

        long gameId = gameService.findLastGameByTableId(sessionDto.getTableId()).getId();

        Table table = tableService.findById(sessionDto.getTableId());

        long userId = userDto.getId();
        table.getCurrentUsers().add(userService.findById(userId));
        tableService.save(table);
        gameService.addUser(gameId, userId);

        return getSendMessage(adminId, "Вы успешно присоединились к игре!");
    }
}
