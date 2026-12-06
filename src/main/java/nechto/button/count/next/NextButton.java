 package nechto.button.count.next;

 import lombok.RequiredArgsConstructor;
 import nechto.button.Button;
 import nechto.cache.SessionCache;
 import nechto.dto.SessionDto;
 import nechto.dto.UserDto;
 import nechto.enums.Status;
 import nechto.service.interfaces.ScoresService;
 import org.springframework.stereotype.Component;
 import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
 import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

 @RequiredArgsConstructor
@Component
public abstract class NextButton implements Button {
    private final SessionCache sessionCache;
    private final ScoresService scoresService;

    @Override
    public abstract nechto.enums.Button getButton();

    @Override
    public BotApiMethod<?> onButtonPressed(CallbackQuery callbackQuery, Long userId) {
        SessionDto sessionDto = sessionCache.get(userId);
        long gameId = sessionDto.getGameId();

        for (UserDto userDto: sessionDto.getSelectedUsers()) {
            scoresService.addStatus(getStatus(), userDto.getId(), gameId);
        }
        sessionDto.getSelectedUsers().clear();
        return null;
    }

    public abstract Status getStatus();
}
