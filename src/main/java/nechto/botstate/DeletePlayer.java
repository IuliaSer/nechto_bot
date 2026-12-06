package nechto.botstate;

import lombok.RequiredArgsConstructor;
import nechto.button.picked.PickedUserToDeleteButton;
import nechto.cache.SessionCache;
import nechto.cache.TableAdminCache;
import nechto.dto.SessionDto;
import nechto.entity.User;
import nechto.mappers.UserMapper;
import nechto.service.interfaces.InlineKeyboardService;
import nechto.service.interfaces.TableService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;

import java.util.List;

import static nechto.enums.BotState.DELETE_PLAYER;
import static nechto.enums.Button.NEXT_DELETE_USER_BUTTON;
import static nechto.utils.BotUtils.getSendMessage;

@RequiredArgsConstructor
@Component
public class DeletePlayer implements BotState {
    private final TableAdminCache tableAdminCache;
    private final InlineKeyboardService inlineKeyboardService;
    private final TableService tableService;
    private final PickedUserToDeleteButton pickedUserToDelete;
    private final SessionCache sessionCache;
    private final UserMapper userMapper;

    @Override
    public nechto.enums.BotState getBotState() {
        return DELETE_PLAYER;
    }

    @Override
    public BotApiMethod<?> process(Message message) {
        long adminId = message.getFrom().getId();
        long tableId = tableAdminCache.get(adminId);

        List<User> users = tableService.findById(tableId).getCurrentUsers();
        SessionDto sessionDto = sessionCache.get(adminId);
        sessionDto.setCurrentUsers(userMapper.convertToListOfUserDto(users));
        return getSendMessage(adminId,
                "Выбери ник игрока(ов), которого(ых) надо удалить из последующих игр за этим столом:",
                inlineKeyboardService.returnButtonsToChooseUser(adminId, NEXT_DELETE_USER_BUTTON, pickedUserToDelete));

    }
}
