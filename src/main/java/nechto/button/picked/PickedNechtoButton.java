package nechto.button.picked;

import nechto.cache.SessionCache;
import nechto.dto.SessionDto;
import nechto.entity.Scores;
import nechto.mappers.UserMapper;
import nechto.service.interfaces.InlineKeyboardService;
import nechto.service.interfaces.ScoresService;
import nechto.service.interfaces.UserService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import static nechto.enums.Button.NEXT_NECHTO_BUTTON;
import static nechto.enums.Button.PICKED_NECHTO_BUTTON;
import static nechto.utils.BotUtils.getEditMessageReplyMarkup;

@Component
public class PickedNechtoButton extends PickedOneTimeButton {
    private final SessionCache sessionCache;
    private final InlineKeyboardService inlineKeyboardService;
    private final ScoresService scoresService;
    private final UserService userService;
    private final UserMapper userMapper;

    public PickedNechtoButton(SessionCache sessionCache, InlineKeyboardService inlineKeyboardService, ScoresService scoresService, UserService userService, UserMapper userMapper) {
        super(sessionCache, inlineKeyboardService, scoresService, userService, userMapper);
        this.sessionCache = sessionCache;
        this.inlineKeyboardService = inlineKeyboardService;
        this.scoresService = scoresService;
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @Override
    public nechto.enums.Button getButton() {
        return PICKED_NECHTO_BUTTON;
    }

    @Override
    public BotApiMethod<?> onButtonPressed(CallbackQuery callbackQuery, Long userId) {

        super.onButtonPressed(callbackQuery, userId);

        return getEditMessageReplyMarkup(
                userId,
                callbackQuery.getMessage().getMessageId(),
                inlineKeyboardService.returnButtonsToChooseUser(userId, NEXT_NECHTO_BUTTON, this));

    }

    private void clearStatusesIfGameIsChanging(SessionDto sessionDto, long userIdToCount) {
        if (sessionDto.isGameIsFinished()) {
            Scores scores = scoresService.findByUserIdAndGameId(userIdToCount, sessionDto.getGameId());
            scoresService.deleteAllStatuses(scores);
        }
    }
}
