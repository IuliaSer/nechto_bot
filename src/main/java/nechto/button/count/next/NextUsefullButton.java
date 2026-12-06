package nechto.button.count.next;

import nechto.button.picked.PickedVictimButton;
import nechto.cache.SessionCache;
import nechto.enums.Button;
import nechto.enums.Status;
import nechto.service.interfaces.InlineKeyboardService;
import nechto.service.interfaces.ScoresService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import static nechto.enums.Button.*;
import static nechto.utils.BotUtils.getEditMessageWithInlineMarkup;

@Component
public class NextUsefullButton extends NextButton {
    private final InlineKeyboardService inlineKeyboardService;
    private final SessionCache sessionCache;
    private final PickedVictimButton pickedVictimButton;

    public NextUsefullButton(SessionCache sessionCache, ScoresService scoresService, InlineKeyboardService inlineKeyboardService, PickedVictimButton pickedVictimButton) {
        super(sessionCache, scoresService);
        this.inlineKeyboardService = inlineKeyboardService;
        this.sessionCache = sessionCache;
        this.pickedVictimButton = pickedVictimButton;
    }

    @Override
    public Button getButton() {
        return NEXT_USEFULL_BUTTON;
    }

    @Override
    public Status getStatus() {
        return Status.USEFULL;
    }

    @Override
    public BotApiMethod<?> onButtonPressed(CallbackQuery callbackQuery, Long userId) {
        super.onButtonPressed(callbackQuery, userId);

        return getEditMessageWithInlineMarkup(userId, callbackQuery.getMessage().getMessageId(),
                "Кто жертва ?",
                inlineKeyboardService.returnButtonsToChooseUser(userId, END_GAME_BUTTON, pickedVictimButton));
    }
}
