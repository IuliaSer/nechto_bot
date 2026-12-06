package nechto.button.count.next;

import nechto.cache.SessionCache;
import nechto.enums.Button;
import nechto.enums.Status;
import nechto.service.InlineKeyboardService;
import nechto.service.ScoresService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import static nechto.enums.Button.NEXT_VICTIM_BUTTON;
import static nechto.utils.BotUtils.getEditMessageReplyMarkup;

@Component
public class NextVictimButton extends NextButton {
    private final InlineKeyboardService inlineKeyboardService;
    private final SessionCache sessionCache;

    public NextVictimButton(SessionCache sessionCache, ScoresService scoresService, InlineKeyboardService inlineKeyboardService) {
        super(sessionCache, scoresService);
        this.inlineKeyboardService = inlineKeyboardService;
        this.sessionCache = sessionCache;
    }

    @Override
    public Button getButton() {
        return NEXT_VICTIM_BUTTON;
    }

    @Override
    public Status getStatus() {
        return Status.VICTIM;
    }

    @Override
    public BotApiMethod<?> onButtonPressed(CallbackQuery callbackQuery, Long userId) {
        super.onButtonPressed(callbackQuery, userId);

        return getEditMessageReplyMarkup(userId, callbackQuery.getMessage().getMessageId(),
                inlineKeyboardService.returnButtonsToEndGame());
    }
}
