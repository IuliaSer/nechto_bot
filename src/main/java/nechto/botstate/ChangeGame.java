package nechto.botstate;

import lombok.RequiredArgsConstructor;
import nechto.button.picked.PickedNechtoButton;
import nechto.cache.SessionCache;
import nechto.dto.SessionDto;
import nechto.dto.UserDto;
import nechto.entity.Scores;
import nechto.service.InlineKeyboardService;
import nechto.service.ScoresService;
import nechto.service.UserService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;

import java.util.ArrayList;
import java.util.List;

import static nechto.enums.BotState.CHANGE_GAME;
import static nechto.enums.Button.NEXT_NECHTO_BUTTON;
import static nechto.utils.BotUtils.getEditMessageWithInlineMarkup;
import static nechto.utils.BotUtils.getSendMessage;

@RequiredArgsConstructor
@Component
public class ChangeGame implements BotState {
    private final SessionCache sessionCache;
    private final InlineKeyboardService inlineKeyboardService;
    private final ScoresService scoresService;
    private final PickedNechtoButton pickedNechtoButton;
    private final UserService userService;

    @Override
    public nechto.enums.BotState getBotState() {
        return CHANGE_GAME;
    }

    @Override
    public BotApiMethod<?> process(Message message) {
        long userId = message.getFrom().getId();

        SessionDto sessionDto = sessionCache.get(userId);
        List<Scores> scoresList = scoresService.findAllByGameId(sessionDto.getGameId());
        for (Scores scores: scoresList) {
            scores.getStatuses().clear();
            scores.setScores(0);
        }
        List<UserDto> users = userService.findAllByGameId(sessionDto.getGameId());
        sessionDto.setAllUsers(new ArrayList<>(users));
        sessionDto.setCurrentUsers(new ArrayList<>(users));
        sessionDto.setSelectedUsers(new ArrayList<>());
        sessionDto.setBurned(new ArrayList<>());
        sessionDto.setFlamethrower(new ArrayList<>(users));
        sessionDto.setBurned(new ArrayList<>(users));
        return getSendMessage(userId,
                "Кто был нечто?",
                inlineKeyboardService.returnButtonsToChooseUser(userId, NEXT_NECHTO_BUTTON, pickedNechtoButton)
        );
    }

}
