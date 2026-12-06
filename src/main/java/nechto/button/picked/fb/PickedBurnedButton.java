package nechto.button.picked.fb;

import nechto.button.picked.PickedUserButton;
import nechto.cache.SessionCache;
import nechto.dto.SessionDto;
import nechto.mappers.UserMapper;
import nechto.service.interfaces.InlineKeyboardService;
import nechto.service.interfaces.ScoresService;
import nechto.service.interfaces.UserService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import static nechto.enums.Button.*;
import static nechto.utils.BotUtils.getEditMessageWithInlineMarkup;

@Component
public class PickedBurnedButton extends PickedUserButton {
    private final SessionCache sessionCache;
    private final InlineKeyboardService inlineKeyboardService;
    private final UserMapper userMapper;
    private final UserService userService;

    public PickedBurnedButton(SessionCache sessionCache, InlineKeyboardService inlineKeyboardService, ScoresService scoresService, UserService userService, UserMapper userMapper) {
        super(sessionCache, userService, userMapper);
        this.sessionCache = sessionCache;
        this.inlineKeyboardService = inlineKeyboardService;
        this.userMapper = userMapper;
        this.userService = userService;
    }

    @Override
    public nechto.enums.Button getButton() {
        return PICKED_BURNED_BUTTON;
    }

    @Override
    public BotApiMethod<?> onButtonPressed(CallbackQuery callbackQuery, Long userId) {
        SessionDto sessionDto = sessionCache.get(userId);

        String buttonName = callbackQuery.getData();
        long userIdToCount = Long.parseLong(buttonName.substring(getButton().name().length() + 1));
        sessionDto.setSelectedBurned(userMapper.convertToUserDto(userService.findById(userIdToCount)));

        return getEditMessageWithInlineMarkup(
                userId,
                callbackQuery.getMessage().getMessageId(),
                "Кто кого сжег?:",
                inlineKeyboardService.returnButtonsToChooseBurnedAndFlamethrower(userId));
    }

}
