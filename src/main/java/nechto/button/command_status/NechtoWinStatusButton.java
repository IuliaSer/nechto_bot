package nechto.button.command_status;

import lombok.RequiredArgsConstructor;
import nechto.button.Button;
import nechto.button.picked.PickedHumanButton;
import nechto.cache.SessionCache;
import nechto.dto.SessionDto;
import nechto.dto.UserDto;
import nechto.enums.Status;
import nechto.service.interfaces.InlineKeyboardService;
import nechto.service.interfaces.ScoresService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import static nechto.enums.Button.NEXT_HUMAN_BUTTON;
import static nechto.enums.Button.WIN_NECHTO_BUTTON;
import static nechto.utils.BotUtils.getEditMessageWithInlineMarkup;

@RequiredArgsConstructor
@Component
public class NechtoWinStatusButton implements Button {
    private final SessionCache sessionCache;
    private final InlineKeyboardService inlineKeyboardService;
    private final PickedHumanButton pickedHumanButton;
    private final ScoresService scoresService;

    @Override
    public nechto.enums.Button getButton() {
        return WIN_NECHTO_BUTTON;
    };

    @Override
    public BotApiMethod<?> onButtonPressed(CallbackQuery callbackQuery, Long userId) {
        SessionDto sessionDto = sessionCache.get(userId);
        long gameId = sessionDto.getGameId();

        UserDto userDto = sessionDto.getAllUsers()
                .stream()
                .filter(u -> !sessionDto.getAllUsersWithoutNechto().contains(u))
                .findFirst().get();
        scoresService.addStatus(Status.WON, userDto.getId(), gameId);
        return getEditMessageWithInlineMarkup(userId, callbackQuery.getMessage().getMessageId(),
                "Выбери людей:",
                inlineKeyboardService.returnButtonsToChooseUser(userId, NEXT_HUMAN_BUTTON, pickedHumanButton));
    }
}
