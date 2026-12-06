package nechto.button;

import lombok.RequiredArgsConstructor;
import nechto.cache.SessionCache;
import nechto.dto.SessionDto;
import nechto.service.interfaces.InlineKeyboardService;
import nechto.service.interfaces.ScoresService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import static nechto.enums.Button.YES_LAST_CONTAMINATED_BUTTON;
import static nechto.enums.Status.LAST_CONTAMINATED_LOOSE;
import static nechto.utils.BotUtils.getEditMessageWithInlineMarkup;

@RequiredArgsConstructor
@Component
public class YesLastContaminatedButton implements Button {
    private final InlineKeyboardService inlineKeyboardService;
    private final ScoresService scoresService;
    private final SessionCache sessionCache;

    @Override
    public nechto.enums.Button getButton() {
        return YES_LAST_CONTAMINATED_BUTTON;
    }

    @Override
    public BotApiMethod<?> onButtonPressed(CallbackQuery callbackQuery, Long adminId) {
        SessionDto sessionDto = sessionCache.get(adminId);
        long userIdToCount = sessionDto.getLastContaminatedId().getId();
        long gameId = sessionDto.getGameId();

        scoresService.addStatus(LAST_CONTAMINATED_LOOSE, userIdToCount, gameId);

        return getEditMessageWithInlineMarkup(
                adminId,
                callbackQuery.getMessage().getMessageId(),
                "Кто кого сжег?",
                inlineKeyboardService.returnButtonsToChooseBurnedAndFlamethrower(adminId));
    }
}
