package nechto.service.interfaces;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

import java.time.YearMonth;
import java.util.Locale;

public interface CalendarInlineKeyboardService {

    InlineKeyboardMarkup buildCalendar(long userId, YearMonth ym, Locale locale);

    InlineKeyboardMarkup buildMonthCalendar(long userId, YearMonth now, Locale ru);

}
