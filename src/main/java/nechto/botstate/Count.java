package nechto.botstate;

import lombok.RequiredArgsConstructor;
import nechto.button.picked.PickedNechtoButton;
import nechto.cache.SessionCache;
import nechto.dto.SessionDto;
import nechto.dto.UserDto;
import nechto.service.interfaces.InlineKeyboardService;
import nechto.service.interfaces.UserService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;

import java.util.ArrayList;
import java.util.List;

import static nechto.enums.Button.NEXT_NECHTO_BUTTON;
import static nechto.utils.BotUtils.getSendMessage;

@Component
@RequiredArgsConstructor
public class Count implements BotState {
    private final SessionCache sessionCache;
    private final InlineKeyboardService inlineKeyboardService;
    private final UserService userService;
    private final PickedNechtoButton pickedNechtoButton;

    @Override
    public nechto.enums.BotState getBotState() {
        return nechto.enums.BotState.COUNT;
    }

    @Override
    public BotApiMethod<?> process(Message message) {
        long userId = message.getFrom().getId();
        SessionDto sessionDto = sessionCache.get(userId);
        if (sessionDto.isGameIsFinished()) {
            throw new RuntimeException("Создайте новую игру!");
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
