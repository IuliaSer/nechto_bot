package nechto.button.picked;

import nechto.cache.SessionCache;
import nechto.mappers.UserMapper;
import nechto.service.interfaces.InlineKeyboardService;
import nechto.service.interfaces.UserService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import static nechto.enums.Button.*;
import static nechto.utils.BotUtils.getEditMessageReplyMarkup;

@Component
public class PickedHumanButton extends PickedUserButton {
    private final InlineKeyboardService inlineKeyboardService;

    public PickedHumanButton(SessionCache sessionCache, InlineKeyboardService inlineKeyboardService, UserService userService, UserMapper userMapper) {
        super(sessionCache, userService, userMapper);
        this.inlineKeyboardService = inlineKeyboardService;
    }

    @Override
    public nechto.enums.Button getButton() {
        return PICKED_HUMAN_BUTTON;
    }

    @Override
    public BotApiMethod<?> onButtonPressed(CallbackQuery callbackQuery, Long userId) {
        super.onButtonPressed(callbackQuery, userId);

        return getEditMessageReplyMarkup(userId, callbackQuery.getMessage().getMessageId(),
                inlineKeyboardService.returnButtonsToChooseUser(userId, NEXT_HUMAN_BUTTON, this));

    }

}
