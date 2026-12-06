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

import static nechto.enums.Button.*;
import static nechto.enums.Status.CONTAMINATED;
import static nechto.utils.BotUtils.getEditMessageWithInlineMarkup;

@Component
public class NextLastContaminatedButton extends NextButton {
    private final InlineKeyboardService inlineKeyboardService;
    private final SessionCache sessionCache;
    private final ScoresService scoresService;

    public NextLastContaminatedButton(SessionCache sessionCache, ScoresService scoresService, ButtonService buttonService, InlineKeyboardService inlineKeyboardService, SessionCache sessionCache1) {
        super(sessionCache, scoresService);
        this.inlineKeyboardService = inlineKeyboardService;
        this.sessionCache = sessionCache;
        this.scoresService = scoresService;
    }

    @Override
    public Button getButton() {
        return NEXT_LAST_CONTAMINATED_BUTTON;
    }

    @Override
    public Status getStatus() {
        return Status.LAST_CONTAMINATED;
    }

    @Override
    public BotApiMethod<?> onButtonPressed(CallbackQuery callbackQuery, Long userId) {
        SessionDto sessionDto = sessionCache.get(userId);

        for (UserDto userDto: sessionDto.getSelectedUsers()) {
            scoresService.deleteStatus(CONTAMINATED, userDto.getId(), sessionDto.getGameId());
            sessionDto.setLastContaminatedId(userDto);
        }
        super.onButtonPressed(callbackQuery, userId);

        return getEditMessageWithInlineMarkup(
                userId,
                callbackQuery.getMessage().getMessageId(),
                "Рискнул(а) играть до конца и проиграл(а)?:",
                inlineKeyboardService.returnButtonsYesNoForLastContaminated(sessionCache.get(userId)));
    }

}
