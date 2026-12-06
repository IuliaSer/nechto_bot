package nechto.button.count.next;

import nechto.button.picked.PickedUsefullButton;
import nechto.cache.SessionCache;
import nechto.dto.SessionDto;
import nechto.enums.Button;
import nechto.enums.Status;
import nechto.service.interfaces.InlineKeyboardService;
import nechto.service.interfaces.ScoresService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import java.util.ArrayList;

import static nechto.enums.Button.NEXT_DANGEROUS_BUTTON;
import static nechto.enums.Button.NEXT_USEFULL_BUTTON;
import static nechto.utils.BotUtils.getEditMessageWithInlineMarkup;

@Component
public class NextDangerousButton extends NextButton {
    private final InlineKeyboardService inlineKeyboardService;
    private final SessionCache sessionCache;
    private final PickedUsefullButton pickedUsefullButton;

    public NextDangerousButton(SessionCache sessionCache, ScoresService scoresService, InlineKeyboardService inlineKeyboardService, PickedUsefullButton pickedUsefullButton) {
        super(sessionCache, scoresService);
        this.inlineKeyboardService = inlineKeyboardService;
        this.sessionCache = sessionCache;
        this.pickedUsefullButton = pickedUsefullButton;
    }

    @Override
    public Button getButton() {
        return NEXT_DANGEROUS_BUTTON;
    }

    @Override
    public Status getStatus() {
        return Status.DANGEROUS;
    }

    @Override
    public BotApiMethod<?> onButtonPressed(CallbackQuery callbackQuery, Long userId) {
        SessionDto sessionDto = sessionCache.get(userId);

        sessionDto.setCurrentUsers(new ArrayList<>(sessionDto.getAllContaminated()));

        super.onButtonPressed(callbackQuery, userId);

        return getEditMessageWithInlineMarkup(userId, callbackQuery.getMessage().getMessageId(),
                "Кто полезный ?:",
                inlineKeyboardService.returnButtonsToChooseUser(userId, NEXT_USEFULL_BUTTON, pickedUsefullButton));
    }
}
