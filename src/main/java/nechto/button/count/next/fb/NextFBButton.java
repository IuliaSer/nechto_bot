package nechto.button.count.next.fb;

import nechto.button.count.next.NextButton;
import nechto.cache.SessionCache;
import nechto.dto.SessionDto;
import nechto.dto.UserDto;
import nechto.entity.Scores;
import nechto.enums.Button;
import nechto.enums.Status;
import nechto.service.interfaces.InlineKeyboardService;
import nechto.service.interfaces.ScoresService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import static nechto.enums.Status.ANTI_HUMAN_FLAMETHROWER;
import static nechto.enums.Status.BURNED;
import static nechto.enums.Status.FLAMETHROWER;
import static nechto.enums.Status.HUMAN;
import static nechto.utils.BotUtils.getEditMessageWithInlineMarkup;

@Component
public abstract class NextFBButton extends NextButton {
    private final InlineKeyboardService inlineKeyboardService;
    private final SessionCache sessionCache;
    private final ScoresService scoresService;

    public NextFBButton(SessionCache sessionCache, ScoresService scoresService, InlineKeyboardService inlineKeyboardService) {
        super(sessionCache, scoresService);
        this.inlineKeyboardService = inlineKeyboardService;
        this.sessionCache = sessionCache;
        this.scoresService = scoresService;
    }

    public abstract Button getButton();

    public abstract Status getStatus();

    @Override
    public BotApiMethod<?> onButtonPressed(CallbackQuery callbackQuery, Long userId) {
        SessionDto sessionDto = sessionCache.get(userId);
        long gameId = sessionDto.getGameId();

        UserDto flamethrower = sessionDto.getSelectedFlamethrower(); //pomenyat s lista na polzovatelya
        UserDto burned = sessionDto.getSelectedBurned();
        if (flamethrower == null || burned == null) {
            return null;
        }
        if (flamethrower.equals(burned)) {
            sessionDto.setSelectedFlamethrower(null);
            sessionDto.setSelectedBurned(null);
            return getEditMessageWithInlineMarkup(
                    userId,
                    callbackQuery.getMessage().getMessageId(),
                    "Самосожжение запрещено! Выбери еще раз:",
                    inlineKeyboardService.returnButtonsToChooseBurnedAndFlamethrower(userId));
        }
        Scores flamethrowerScores = scoresService.findByUserIdAndGameId(flamethrower.getId(), gameId);
        Scores burnedScores = scoresService.findByUserIdAndGameId(burned.getId(), gameId);

        if (flamethrowerScores.getStatuses().contains(HUMAN) && burnedScores.getStatuses().contains(HUMAN)) {
            scoresService.addStatus(ANTI_HUMAN_FLAMETHROWER, flamethrower.getId(), gameId);
        } else {
            scoresService.addStatus(FLAMETHROWER, flamethrower.getId(), gameId);
        }
        scoresService.addStatus(BURNED, burned.getId(), gameId);

        return null;

    }

}
