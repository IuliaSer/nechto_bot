package nechto.button.picked;

import nechto.cache.SessionCache;
import nechto.dto.SessionDto;
import nechto.mappers.UserMapper;
import nechto.service.interfaces.InlineKeyboardService;
import nechto.service.interfaces.ScoresService;
import nechto.service.interfaces.UserService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

@Component
public abstract class PickedOneTimeButton extends PickedUserButton {
    private final SessionCache sessionCache;
    private final InlineKeyboardService inlineKeyboardService;

    public PickedOneTimeButton(SessionCache sessionCache, InlineKeyboardService inlineKeyboardService, ScoresService scoresService, UserService userService, UserMapper userMapper) {
        super(sessionCache, userService, userMapper);
        this.sessionCache = sessionCache;
        this.inlineKeyboardService = inlineKeyboardService;
    }

    public abstract nechto.enums.Button getButton();

    @Override
    public BotApiMethod<?> onButtonPressed(CallbackQuery callbackQuery, Long adminId) {
        SessionDto sessionDto = sessionCache.get(adminId);
        sessionDto.getSelectedUsers().clear(); //снимает выбранного игрока, так-как он может быть только один

        super.onButtonPressed(callbackQuery, adminId);
        return null;
    }

}
