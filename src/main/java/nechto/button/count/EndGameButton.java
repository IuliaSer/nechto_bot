package nechto.button.count;

import lombok.RequiredArgsConstructor;
import nechto.button.Button;
import nechto.button.ButtonService;
import nechto.cache.BotStateCache;
import nechto.cache.SessionCache;
import nechto.exception.FlamethrowerDisbalanceException;
import nechto.service.interfaces.ScoresService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import static nechto.enums.Button.END_GAME_BUTTON;
import static nechto.utils.BotUtils.getSendMessage;

@RequiredArgsConstructor
@Component
public class EndGameButton implements Button {
    private final ScoresService scoresService;
    private final SessionCache sessionCache;
    private final ButtonService buttonService;
    private final BotStateCache botStateCache;

    @Override
    public nechto.enums.Button getButton() {
        return END_GAME_BUTTON;
    }

    @Override
    public BotApiMethod<?> onButtonPressed(CallbackQuery callbackQuery, Long userId) {
        long gameId = sessionCache.get(userId).getGameId();

        try {
            scoresService.countAndSaveAll(gameId);
        } catch (FlamethrowerDisbalanceException e) {
            return getSendMessage(userId, e.getMessage());
        }

        sessionCache.get(userId).setGameIsFinished(true);

        buttonService.clearCache();
        botStateCache.clear();

        return getSendMessage(userId, "Успешно посчитано");
    }
}
