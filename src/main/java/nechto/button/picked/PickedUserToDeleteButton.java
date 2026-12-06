package nechto.button.picked;

import nechto.cache.SessionCache;
import nechto.mappers.UserMapper;
import nechto.service.interfaces.InlineKeyboardService;
import nechto.service.interfaces.UserService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import static nechto.enums.Button.NEXT_DELETE_USER_BUTTON;
import static nechto.enums.Button.PICKED_USER_BUTTON_TO_DELETE;
import static nechto.utils.BotUtils.getEditMessageReplyMarkup;

@Component
public class PickedUserToDeleteButton extends PickedUserButton {
    private final InlineKeyboardService inlineKeyboardService;

    public PickedUserToDeleteButton(SessionCache sessionCache, UserService userService, UserMapper userMapper, InlineKeyboardService inlineKeyboardService) {
        super(sessionCache, userService, userMapper);
        this.inlineKeyboardService = inlineKeyboardService;
    }

    @Override
    public nechto.enums.Button getButton() {
        return PICKED_USER_BUTTON_TO_DELETE;
    }

    @Override
    public BotApiMethod<?> onButtonPressed(CallbackQuery callbackQuery, Long userId) {
        super.onButtonPressed(callbackQuery, userId);
        return getEditMessageReplyMarkup(userId, callbackQuery.getMessage().getMessageId(),
                inlineKeyboardService.returnButtonsToChooseUser(userId, NEXT_DELETE_USER_BUTTON, this));
    }

}
