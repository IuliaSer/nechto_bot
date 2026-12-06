package nechto.botstate;

import lombok.RequiredArgsConstructor;
import nechto.cache.BotStateCache;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;

import static nechto.enums.BotState.ADD_USER_BY_HAND;
import static nechto.utils.BotUtils.getSendMessage;

@Component
@RequiredArgsConstructor
public class AddUserByHandStart implements BotState {
    private final BotStateCache botStateCache;

    @Override
    public nechto.enums.BotState getBotState() {
        return nechto.enums.BotState.ADD_USER_BY_HAND_START;
    }

    @Override
    public BotApiMethod<?> process(Message message) {
        long userId = message.getFrom().getId();
        botStateCache.saveBotState(userId, ADD_USER_BY_HAND);
        return getSendMessage(userId, "Введи ник игрока, которого надо добавить за стол:");
    }
}
