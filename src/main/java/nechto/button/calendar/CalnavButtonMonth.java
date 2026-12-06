package nechto.button.calendar;

import lombok.RequiredArgsConstructor;
import nechto.button.Button;
import nechto.service.interfaces.CalendarInlineKeyboardService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import java.time.YearMonth;
import java.util.Locale;

import static nechto.enums.Button.CALNAV_BUTTON_MONTH;
import static nechto.utils.BotUtils.getEditMessageWithInlineMarkup;

@RequiredArgsConstructor
@Component
public class CalnavButtonMonth implements Button {
    private final CalendarInlineKeyboardService calendarInlineKeyboardService;

    @Override
    public nechto.enums.Button getButton() {
        return CALNAV_BUTTON_MONTH;
    }

    @Override
    public BotApiMethod<?> onButtonPressed(CallbackQuery callbackQuery, Long userId) {
        YearMonth target = YearMonth.parse(callbackQuery.getData().substring(CALNAV_BUTTON_MONTH.name().length() + 1));
        return getEditMessageWithInlineMarkup(userId, callbackQuery.getMessage().getMessageId(),
                String.format("Вы выбрали месяц %s", target.getMonth()),
                calendarInlineKeyboardService.buildMonthCalendar(userId, target, Locale.forLanguageTag("ru")));
    }
}
