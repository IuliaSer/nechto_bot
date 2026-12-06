package nechto.botstate.calendar;

import lombok.RequiredArgsConstructor;
import nechto.botstate.BotState;
import nechto.service.interfaces.CalendarInlineKeyboardService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;

import java.time.YearMonth;
import java.util.Locale;

import static nechto.enums.BotState.SHOW_RESULTS_FOR_A_MONTH;
import static nechto.utils.BotUtils.getSendMessage;

@RequiredArgsConstructor
@Component
public class ShowResultsForAMonth implements BotState {
    private final CalendarInlineKeyboardService calendarInlineKeyboardService;

    @Override
    public nechto.enums.BotState getBotState() {
        return SHOW_RESULTS_FOR_A_MONTH;
    }

    @Override
    public BotApiMethod<?> process(Message message) {
        long userId = message.getFrom().getId();
        return getSendMessage(userId, "Выбери месяц:",
                calendarInlineKeyboardService.buildMonthCalendar(userId, YearMonth.now(), Locale.forLanguageTag("ru")));
    }
}
