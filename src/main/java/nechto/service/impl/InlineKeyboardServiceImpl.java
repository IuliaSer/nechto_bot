package nechto.service.impl;

import lombok.RequiredArgsConstructor;
import nechto.button.picked.PickedUserButton;
import nechto.cache.SessionCache;
import nechto.dto.SessionDto;
import nechto.dto.UserDto;
import nechto.entity.Table;
import nechto.enums.Button;
import nechto.service.interfaces.InlineKeyboardService;
import nechto.utils.InlineKeyboardUtils;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import static java.lang.String.format;
import static nechto.enums.Button.*;
import static nechto.utils.InlineKeyboardUtils.*;

@RequiredArgsConstructor
@Component
public class InlineKeyboardServiceImpl implements InlineKeyboardService {
    private final SessionCache sessionCache;
    private int AMOUNT_OF_COLUMNS = 2;

    @Override
    public InlineKeyboardMarkup returnButtonsToChooseUser(Long userId, Button nextButton, PickedUserButton pickedButton) {
        InlineKeyboardButton button;
        if (nextButton.equals(END_GAME_BUTTON)) {
            button = createButton("Закончить игру", nextButton.name());
        } else {
            button = createButton("Далее", nextButton.name());
        }

        List<List<InlineKeyboardButton>> rowsInLine = selectMultipleUsersButtonsToInlineKeyboard(sessionCache.get(userId), pickedButton.getButton(), button);

        return createInlineKeyboard(rowsInLine);
    }

    @Override
    public InlineKeyboardMarkup returnButtonsWithCommandStatuses(Long chatId) {
        var nechtoWin = createButton("Нечто", WIN_NECHTO_BUTTON.name());
        var nechtoLoose = createButton("Люди", WIN_PEOPLE_BUTTON.name());

        List<InlineKeyboardButton> rowInLine = List.of(nechtoWin, nechtoLoose);
        return createInlineKeyboard(rowInLine);
    }

    @Override
    public InlineKeyboardMarkup returnButtonsYesNoForLastContaminated(SessionDto sessionDto) {
        var buttonYes = createButton("Да", YES_LAST_CONTAMINATED_BUTTON.name());
        var buttonNo = createButton("Нет", NO_LAST_CONTAMINATED_BUTTON.name());

        List<InlineKeyboardButton> rowInLine = List.of(buttonYes, buttonNo);
        return createInlineKeyboard(rowInLine);
    }

    @Override
    public InlineKeyboardMarkup returnButtonsToChooseBurnedAndFlamethrower(Long chatId) {
        var nextButton = createButton("Еще кого-то сожгли", NEXT_FLAMETHROWER_BURNED_BUTTON.name());
        var finalNextButton = createButton("Далее", NEXT_FINAL_FLAMETHROWER_BURNED_BUTTON.name());
        var flamethrowerHeader = createButton("Огнемётчик", "noop");
        var burnedHeader = createButton("Сгоревший", "noop");

        List<InlineKeyboardButton> headers = List.of(flamethrowerHeader, burnedHeader);

        List<InlineKeyboardButton> nextButtonInline = List.of(nextButton);
        List<InlineKeyboardButton> finalNextButtonInline = List.of(finalNextButton);

        List<List<InlineKeyboardButton>> rowsInLine = new ArrayList<>();
        
        rowsInLine.add(headers);

        Iterator<UserDto> flamethrower = sessionCache.get(chatId).getFlamethrower().iterator();
        Iterator<UserDto> burned = sessionCache.get(chatId).getBurned().iterator();

        while (flamethrower.hasNext()) {
            UserDto flamethrowerUser = flamethrower.next();
            String callbackDNFlamethrower = PICKED_FLAMETHROWER_BUTTON + ":" + flamethrowerUser.getId();
            var buttonFlamethrower = createUserButton(flamethrowerUser, callbackDNFlamethrower, sessionCache.get(chatId).getSelectedFlamethrower());
            if (burned.hasNext()) {
                UserDto burnedUser = burned.next();
                String callbackDNBurned = PICKED_BURNED_BUTTON + ":" + burnedUser.getId();
                var buttonBurned = createUserButton(burnedUser, callbackDNBurned, sessionCache.get(chatId).getSelectedBurned());
                rowsInLine.add(List.of(buttonFlamethrower, buttonBurned));
            } else {
                var emptyButton = createButton("-", "noop");
                rowsInLine.add(List.of(buttonFlamethrower, emptyButton));
            }
        }
        rowsInLine.add(nextButtonInline);
        rowsInLine.add(finalNextButtonInline);
        return createInlineKeyboard(rowsInLine);
    }

    @Override
    public InlineKeyboardMarkup returnButtonsWithTables(List<Table> tables) {
        List<List<InlineKeyboardButton>> rowsInLine = addTablesButtonsToInlineKeyboard(tables, PICKED_TABLE_BUTTON);

        return createInlineKeyboard(rowsInLine);
    }

    private List<List<InlineKeyboardButton>> addTablesButtonsToInlineKeyboard(List<Table> tables, Button tableButton) {
        List<List<InlineKeyboardButton>> rowsInLine = new ArrayList<>();
        int buttonsInRow = 0;
        int lastRow = tables.size() / 3;
        int amountOfRows = 0;
        int amountOfRowsInLastRow = tables.size() % 3;

        List<InlineKeyboardButton> rowInLine = new ArrayList<>();
        for (Table table : tables) {
            String callbackDataName = tableButton.toString() + ":" + table.getId();
            var buttonTableName = createButton(table.getName(), callbackDataName);

            rowInLine.add(buttonTableName);
            buttonsInRow++;
            if (buttonsInRow == 3 || (amountOfRows == lastRow && buttonsInRow == amountOfRowsInLastRow)) {
                rowsInLine.add(rowInLine);
                rowInLine = new ArrayList<>();
                buttonsInRow = 0;
                amountOfRows++;
            }
//            buttonService.putButtonsToButtonCache(callbackDataName);
        }
        return rowsInLine;
    }

    private List<List<InlineKeyboardButton>> selectMultipleUsersButtonsToInlineKeyboard(SessionDto sessionDto, Button userButton, InlineKeyboardButton nextButton) {
        List<UserDto> users = sessionDto.getCurrentUsers();
        List<UserDto> selectedUsers = sessionDto.getSelectedUsers();
        List<List<InlineKeyboardButton>> rowsInLine = new ArrayList<>();
        int buttonsInRow = 0;
        int lastRow = users.size() / AMOUNT_OF_COLUMNS;
        int amountOfRows = 0;
        int amountOfRowsInLastRow = users.size() % AMOUNT_OF_COLUMNS;
        List<InlineKeyboardButton> rowInLine = new ArrayList<>();

        for (UserDto user : users) {
            String callbackDataName = userButton.toString() + ":" + user.getId();
            var buttonUser = InlineKeyboardUtils.createUserButton(user, callbackDataName, selectedUsers);

            rowInLine.add(buttonUser);
            buttonsInRow++;
            if (buttonsInRow == AMOUNT_OF_COLUMNS || (amountOfRows == lastRow && buttonsInRow == amountOfRowsInLastRow)) {
                rowsInLine.add(rowInLine);
                rowInLine = new ArrayList<>();
                buttonsInRow = 0;
                amountOfRows++;
            }
//            buttonService.putButtonsToButtonCache(callbackDataName);
        }
        rowsInLine.add(List.of(nextButton));
        return rowsInLine;
    }
    
    @Override
    public InlineKeyboardMarkup returnButtonsToEndGame() {
        var buttonEndGame = createButton("Закончить игру", END_GAME_BUTTON.name());

        List<InlineKeyboardButton> rowInLine = List.of(buttonEndGame);
        return createInlineKeyboard(rowInLine);
    }

}
