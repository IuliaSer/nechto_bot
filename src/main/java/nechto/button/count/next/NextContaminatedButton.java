package nechto.button.count.next;

import nechto.button.ButtonService;
import nechto.button.picked.fb.PickedFlamethrowerButton;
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

import static nechto.enums.Button.NEXT_CONTAMINATED_BUTTON;
import static nechto.enums.Status.LOOSE;
import static nechto.utils.BotUtils.getEditMessageWithInlineMarkup;

@Component
public class NextContaminatedButton extends NextButton {
    private final InlineKeyboardService inlineKeyboardService;
    private final SessionCache sessionCache;
    private final ScoresService scoresService;

    public NextContaminatedButton(SessionCache sessionCache, ScoresService scoresService, ButtonService buttonService, InlineKeyboardService inlineKeyboardService, SessionCache sessionCache1, PickedFlamethrowerButton pickedFlamethrowerButton) {
        super(sessionCache, scoresService);
        this.inlineKeyboardService = inlineKeyboardService;
        this.sessionCache = sessionCache;
        this.scoresService = scoresService;
    }

    @Override
    public Button getButton() {
        return NEXT_CONTAMINATED_BUTTON;
    }

    @Override
    public Status getStatus() {
        return Status.CONTAMINATED;
    }

    @Override
    public BotApiMethod<?> onButtonPressed(CallbackQuery callbackQuery, Long userId) {
        SessionDto sessionDto = sessionCache.get(userId);
        List<UserDto> users = sessionCache.get(userId).getCurrentUsers();
        List<UserDto> selected = sessionCache.get(userId).getSelectedUsers();
        long gameId = sessionDto.getGameId();
        sessionDto.setAllContaminated(new ArrayList<>(selected));

        users.stream()
                .filter(u -> !selected.contains(u))
                        .forEach(userDto -> {
                            scoresService.addStatus(Status.HUMAN, userDto.getId(), sessionDto.getGameId());
                            scoresService.addStatus(Status.WON, userDto.getId(), sessionDto.getGameId());
                        }
                        );
        for (UserDto userDto: sessionDto.getSelectedUsers()) {
            scoresService.addStatus(LOOSE, userDto.getId(), gameId);
        }

        super.onButtonPressed(callbackQuery, userId);
        return getEditMessageWithInlineMarkup(
                userId,
                callbackQuery.getMessage().getMessageId(),
                "Кто кого сжег?:",
                inlineKeyboardService.returnButtonsToChooseBurnedAndFlamethrower(userId));
    }

}
