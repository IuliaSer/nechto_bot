package nechto.service.impl;

import lombok.RequiredArgsConstructor;
import nechto.service.interfaces.CalendarInlineKeyboardService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static nechto.enums.Button.*;
import static nechto.utils.InlineKeyboardUtils.createButton;
import static nechto.utils.InlineKeyboardUtils.createInlineKeyboard;

@RequiredArgsConstructor
@Component
public class CalendarInlineKeyboardServiceImpl implements CalendarInlineKeyboardService {

    @Override
    public InlineKeyboardMarkup buildMonthCalendar(long userId, YearMonth ym, Locale locale) {
        String title = ym.getMonth().getDisplayName(TextStyle.FULL_STANDALONE, locale) + " " + ym.getYear();
        var confirmMonth = createButton("Посмотреть за месяц", CONFIRM_MONTH_BUTTON.name() + ":"
                + ym.format(DateTimeFormatter.ofPattern("yyyy-MM")));

        List<InlineKeyboardButton> rowInLine = List.of(
                createButton("◀️", CALNAV_BUTTON_MONTH.name() + ":" + ym.minusMonths(1)),
                createButton("📅 " + title, CALNOOP_BUTTON.name()),
                createButton("▶️", CALNAV_BUTTON_MONTH.name() + ":" + ym.plusMonths(1)));
        List<InlineKeyboardButton> rowInLine2 = List.of(confirmMonth);

        return createInlineKeyboard(rowInLine, rowInLine2);
    }

    @Override
    public InlineKeyboardMarkup buildCalendar(long userId, YearMonth ym, Locale locale) {
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        // Заголовок с месяцем
        String title = ym.getMonth().getDisplayName(TextStyle.FULL_STANDALONE, locale) + " " + ym.getYear();

        rows.add(List.of(
                createButton("◀️", CALNAV_BUTTON.name() + ":" + ym.minusMonths(1)),
                createButton("📅 " + title, CALNOOP_BUTTON.name()),
                createButton("▶️", CALNAV_BUTTON.name() + ":" + ym.plusMonths(1))));

        // Шапка дней недели (Пн..Вс)
        DayOfWeek firstDow = DayOfWeek.MONDAY;
        List<InlineKeyboardButton> dowRow = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            DayOfWeek dow = firstDow.plus(i);
            dowRow.add(createButton(dow.getDisplayName(TextStyle.NARROW, locale), CALNOOP_BUTTON.name()));
        }
        rows.add(dowRow);

        // Пустые ячейки до первого дня
        LocalDate first = ym.atDay(1);
        int shift = (first.getDayOfWeek().getValue() - firstDow.getValue() + 7) % 7;
        List<InlineKeyboardButton> week = new ArrayList<>();
        for (int i = 0; i < shift; i++) {
            week.add(createButton(" ", CALNOOP_BUTTON.name()));
        }
        for (int d = 1; d <= ym.lengthOfMonth(); d++) {
            LocalDate date = ym.atDay(d);
            week.add(createButton(String.valueOf(d), CAL_BUTTON.name() + ":" + date));
            if (week.size() == 7) {
                rows.add(week); week = new ArrayList<>();
            }
        }
        if (!week.isEmpty()) {
            while (week.size() < 7) {
                week.add(createButton(" ", CALNOOP_BUTTON.name()));
            }
            rows.add(week);
        }
        return new InlineKeyboardMarkup(rows);
    }

}
