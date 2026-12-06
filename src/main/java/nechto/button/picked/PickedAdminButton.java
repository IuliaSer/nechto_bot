package nechto.button.picked;

import nechto.cache.SessionCache;
import nechto.mappers.UserMapper;
import nechto.service.interfaces.InlineKeyboardService;
import nechto.service.interfaces.UserService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import static nechto.enums.Button.NEXT_ADMINS_BUTTON;
import static nechto.enums.Button.PICKED_ADMIN_BUTTON;
import static nechto.utils.BotUtils.getEditMessageReplyMarkup;

@Component
public class PickedAdminButton extends PickedUserButton {
    private final InlineKeyboardService inlineKeyboardService;

    public PickedAdminButton(SessionCache sessionCache, UserService userService, UserMapper userMapper, InlineKeyboardService inlineKeyboardService) {
        super(sessionCache, userService, userMapper);
        this.inlineKeyboardService = inlineKeyboardService;
    }

    @Override
    public nechto.enums.Button getButton() {
        return PICKED_ADMIN_BUTTON;
    }

    @Override
    public BotApiMethod<?> onButtonPressed(CallbackQuery callbackQuery, Long userId) {
        super.onButtonPressed(callbackQuery, userId);
        return getEditMessageReplyMarkup(userId, callbackQuery.getMessage().getMessageId(),
                inlineKeyboardService.returnButtonsToChooseUser(userId, NEXT_ADMINS_BUTTON, this));
    }

}
