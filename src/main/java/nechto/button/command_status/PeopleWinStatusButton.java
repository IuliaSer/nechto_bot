package nechto.button.command_status;

import lombok.AllArgsConstructor;
import nechto.button.Button;
import nechto.button.picked.PickedContaminatedButton;
import nechto.cache.SessionCache;
import nechto.service.interfaces.InlineKeyboardService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import static nechto.enums.Button.NEXT_CONTAMINATED_BUTTON;
import static nechto.enums.CommandStatus.PEOPLE_WIN;
import static nechto.utils.BotUtils.getEditMessageWithInlineMarkup;

@AllArgsConstructor
@Component
public class PeopleWinStatusButton implements Button {
    private final SessionCache sessionCache;
    private final InlineKeyboardService inlineKeyboardService;
    private final PickedContaminatedButton pickedContaminatedButton;

    @Override
    public nechto.enums.Button getButton() {
        return nechto.enums.Button.WIN_PEOPLE_BUTTON;
    };

    @Override
    public BotApiMethod<?> onButtonPressed(CallbackQuery callbackQuery, Long userId) {
        sessionCache.get(userId).setCommandStatus(PEOPLE_WIN);

        return getEditMessageWithInlineMarkup(userId, callbackQuery.getMessage().getMessageId(),
                "Выбери зараженных:",
                inlineKeyboardService.returnButtonsToChooseUser(userId, NEXT_CONTAMINATED_BUTTON, pickedContaminatedButton));
    }
}
