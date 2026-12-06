package nechto.button.count.next.fb;

import nechto.button.picked.PickedDangerousButton;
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

import java.util.ArrayList;
import java.util.List;

import static nechto.enums.Button.NEXT_DANGEROUS_BUTTON;
import static nechto.enums.Button.NEXT_FINAL_FLAMETHROWER_BURNED_BUTTON;
import static nechto.utils.BotUtils.getEditMessageWithInlineMarkup;

@Component
public class NextFinalFlamethrowerButton extends NextFBButton {
    private final InlineKeyboardService inlineKeyboardService;
    private final SessionCache sessionCache;
    private final PickedDangerousButton pickedDangerousButton;

    public NextFinalFlamethrowerButton(SessionCache sessionCache, ScoresService scoresService, InlineKeyboardService inlineKeyboardService, PickedDangerousButton pickedDangerousButton) {
        super(sessionCache, scoresService, inlineKeyboardService);
        this.inlineKeyboardService = inlineKeyboardService;
        this.sessionCache = sessionCache;
        this.pickedDangerousButton = pickedDangerousButton;
    }

    @Override
    public Button getButton() {
        return NEXT_FINAL_FLAMETHROWER_BURNED_BUTTON;
    }

    @Override
    public Status getStatus() {
        return Status.FLAMETHROWER;
    }

    @Override
    public BotApiMethod<?> onButtonPressed(CallbackQuery callbackQuery, Long userId) {
        List<UserDto> usersWithoutNechto = sessionCache.get(userId).getAllUsersWithoutNechto();
        sessionCache.get(userId).setCurrentUsers(new ArrayList<>(usersWithoutNechto));
        SessionDto sessionDto = sessionCache.get(userId);

        BotApiMethod<?> result = super.onButtonPressed(callbackQuery, userId);
        if (result != null) {
            return result;
        }
        sessionDto.setSelectedFlamethrower(null);
        sessionDto.setSelectedBurned(null);
        return getEditMessageWithInlineMarkup(
                userId,
                callbackQuery.getMessage().getMessageId(),
                "Кто опасный?:",
                inlineKeyboardService.returnButtonsToChooseUser(userId, NEXT_DANGEROUS_BUTTON, pickedDangerousButton));
    }

}
