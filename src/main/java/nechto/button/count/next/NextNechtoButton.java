package nechto.button.count.next;

import nechto.button.ButtonService;
import nechto.cache.SessionCache;
import nechto.dto.SessionDto;
import nechto.dto.UserDto;
import nechto.enums.Button;
import nechto.enums.Status;
import nechto.service.interfaces.InlineKeyboardService;
import nechto.service.interfaces.ScoresService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import java.util.ArrayList;
import java.util.List;

import static nechto.enums.Button.NEXT_NECHTO_BUTTON;
import static nechto.utils.BotUtils.getButtonNameWithMessageId;
import static nechto.utils.BotUtils.getSendMessage;

@Component
public class NextNechtoButton extends NextButton {
    private final InlineKeyboardService inlineKeyboardService;
    private final SessionCache sessionCache;

    public NextNechtoButton(SessionCache sessionCache, ScoresService scoresService, ButtonService buttonService, InlineKeyboardService inlineKeyboardService, SessionCache sessionCache1) {
        super(sessionCache, scoresService);
        this.inlineKeyboardService = inlineKeyboardService;
        this.sessionCache = sessionCache;
    }

    @Override
    public Button getButton() {
        return NEXT_NECHTO_BUTTON;
    }

    @Override
    public Status getStatus() {
        return Status.NECHTO;
    }

    @Override
    public BotApiMethod<?> onButtonPressed(CallbackQuery callbackQuery, Long userId) {
        SessionDto sessionDto = sessionCache.get(userId);
        List<UserDto> currentUsers = sessionDto.getCurrentUsers();

        currentUsers.remove(sessionDto.getSelectedUsers().get(0)); //обновить пользователей с учетом выбранного нечто
        sessionDto.setAllUsersWithoutNechto(new ArrayList<>(currentUsers));

        super.onButtonPressed(callbackQuery, userId);
        return getSendMessage(userId, "Кто победил?:",
                inlineKeyboardService.returnButtonsWithCommandStatuses(userId));
    }

}
