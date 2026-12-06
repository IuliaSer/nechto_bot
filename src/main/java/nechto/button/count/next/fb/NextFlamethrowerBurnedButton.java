package nechto.button.count.next.fb;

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

import static nechto.enums.Button.NEXT_FLAMETHROWER_BURNED_BUTTON;
import static nechto.utils.BotUtils.getEditMessageWithInlineMarkup;

@Component
public class NextFlamethrowerBurnedButton extends NextFBButton {
    private final InlineKeyboardService inlineKeyboardService;
    private final SessionCache sessionCache;

    public NextFlamethrowerBurnedButton(SessionCache sessionCache, ScoresService scoresService, InlineKeyboardService inlineKeyboardService) {
        super(sessionCache, scoresService, inlineKeyboardService);
        this.inlineKeyboardService = inlineKeyboardService;
        this.sessionCache = sessionCache;
    }

    @Override
    public Button getButton() {
        return NEXT_FLAMETHROWER_BURNED_BUTTON;
    }

    @Override
    public Status getStatus() {
        return Status.FLAMETHROWER;
    }

    @Override
    public BotApiMethod<?> onButtonPressed(CallbackQuery callbackQuery, Long userId) {

        BotApiMethod<?> result = super.onButtonPressed(callbackQuery, userId);
        if (result != null) {
            return result;
        }
        SessionDto sessionDto = sessionCache.get(userId);
        UserDto burned = sessionDto.getSelectedBurned();
        if (burned != null) {
            sessionDto.getBurned().remove(burned); //удалить из следующей выборки т.к уже сгорел
        }
        sessionDto.setSelectedFlamethrower(null);
        sessionDto.setSelectedBurned(null);
        return getEditMessageWithInlineMarkup(
                userId,
                callbackQuery.getMessage().getMessageId(),
                "Кто кого сжег?:",
                inlineKeyboardService.returnButtonsToChooseBurnedAndFlamethrower(userId));
    }

}
