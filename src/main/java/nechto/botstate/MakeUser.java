package nechto.botstate;

import lombok.RequiredArgsConstructor;
import nechto.button.picked.PickedAdminButton;
import nechto.cache.SessionCache;
import nechto.dto.SessionDto;
import nechto.service.interfaces.InlineKeyboardService;
import nechto.service.interfaces.UserService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;

import java.util.ArrayList;

import static nechto.enums.BotState.MAKE_USER;
import static nechto.enums.Button.NEXT_ADMINS_BUTTON;
import static nechto.utils.BotUtils.getSendMessage;

@Component
@RequiredArgsConstructor
public class MakeUser implements BotState {
    private final InlineKeyboardService inlineKeyboardService;
    private final PickedAdminButton pickedAdminButton;
    private final SessionCache sessionCache;
    private final UserService userService;

    @Override
    public nechto.enums.BotState getBotState() {
        return MAKE_USER;
    }

    @Override
    public BotApiMethod<?> process(Message message) {
        long userId = message.getFrom().getId();
        SessionDto sessionDto = sessionCache.get(userId);
        sessionDto.setCurrentUsers(new ArrayList<>(userService.findAllAdmins()));
        sessionDto.setSelectedUsers(new ArrayList<>());

        return getSendMessage(userId, "Выбери ник игрока, у которого надо забрать права админа:",
            inlineKeyboardService.returnButtonsToChooseUser(userId, NEXT_ADMINS_BUTTON, pickedAdminButton));
    }
}
