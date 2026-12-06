package nechto.button.count.next;

import nechto.button.picked.PickedLastContaminatedButton;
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

import static nechto.enums.Button.*;
import static nechto.enums.Status.LOOSE;
import static nechto.utils.BotUtils.getEditMessageWithInlineMarkup;

@Component
public class NextHumanButton extends NextButton {
    private final InlineKeyboardService inlineKeyboardService;
    private final PickedLastContaminatedButton pickedLastContaminatedButton;
    private final SessionCache sessionCache;
    private final ScoresService scoresService;

    public NextHumanButton(SessionCache sessionCache, ScoresService scoresService, InlineKeyboardService inlineKeyboardService, PickedLastContaminatedButton pickedLastContaminatedButton) {
        super(sessionCache, scoresService);
        this.inlineKeyboardService = inlineKeyboardService;
        this.pickedLastContaminatedButton = pickedLastContaminatedButton;
        this.sessionCache = sessionCache;
        this.scoresService = scoresService;
    }

    @Override
    public Button getButton() {
        return NEXT_HUMAN_BUTTON;
    }

    @Override
    public Status getStatus() {
        return Status.HUMAN;
    }

    @Override
    public BotApiMethod<?> onButtonPressed(CallbackQuery callbackQuery, Long userId) {
        SessionDto sessionDto = sessionCache.get(userId);
        long gameId = sessionDto.getGameId();

        List<UserDto> users = sessionDto.getCurrentUsers();
        sessionDto.setAllHuman(new ArrayList<>(sessionDto.getSelectedUsers()));

        users.removeAll(sessionDto.getSelectedUsers()); //тут зараженные

        sessionDto.setAllContaminated(new ArrayList<>(users));

        for (UserDto userDto: users) {
            scoresService.addStatus(Status.CONTAMINATED, userDto.getId(), gameId);
            scoresService.addStatus(Status.WON, userDto.getId(), gameId);
        }
        for (UserDto userDto: sessionDto.getSelectedUsers()) {
            scoresService.addStatus(LOOSE, userDto.getId(), gameId);
        }
        super.onButtonPressed(callbackQuery, userId);

        return getEditMessageWithInlineMarkup(
                userId,
                callbackQuery.getMessage().getMessageId(),
                "Кто последний зараженный:",
                inlineKeyboardService.returnButtonsToChooseUser(userId, NEXT_LAST_CONTAMINATED_BUTTON, pickedLastContaminatedButton));
    }

}
