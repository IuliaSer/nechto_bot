package nechto.button.picked;

import nechto.cache.SessionCache;
import nechto.mappers.UserMapper;
import nechto.service.interfaces.InlineKeyboardService;
import nechto.service.interfaces.ScoresService;
import nechto.service.interfaces.UserService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import static nechto.enums.Button.*;
import static nechto.utils.BotUtils.getEditMessageReplyMarkup;

@Component
public class PickedVictimButton extends PickedOneTimeButton {
    private final SessionCache sessionCache;
    private final InlineKeyboardService inlineKeyboardService;

    public PickedVictimButton(SessionCache sessionCache, InlineKeyboardService inlineKeyboardService, ScoresService scoresService, UserService userService, UserMapper userMapper) {
        super(sessionCache, inlineKeyboardService, scoresService, userService, userMapper);
        this.sessionCache = sessionCache;
        this.inlineKeyboardService = inlineKeyboardService;
    }

    @Override
    public nechto.enums.Button getButton() {
        return PICKED_VICTIM_BUTTON;
    }

    @Override
    public BotApiMethod<?> onButtonPressed(CallbackQuery callbackQuery, Long userId) {
        super.onButtonPressed(callbackQuery, userId);

        return getEditMessageReplyMarkup(userId, callbackQuery.getMessage().getMessageId(),
                inlineKeyboardService.returnButtonsToChooseUser(userId, END_GAME_BUTTON, this));

    }

}
