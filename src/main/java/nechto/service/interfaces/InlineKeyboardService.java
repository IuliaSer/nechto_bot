package nechto.service.interfaces;

import nechto.button.picked.PickedUserButton;
import nechto.dto.SessionDto;
import nechto.entity.Table;
import nechto.enums.Button;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

import java.util.List;

public interface InlineKeyboardService {
    InlineKeyboardMarkup returnButtonsToChooseUser(Long userId, Button nextButton, PickedUserButton pickedButton);

    InlineKeyboardMarkup returnButtonsWithCommandStatuses(Long chatId);

    InlineKeyboardMarkup returnButtonsYesNoForLastContaminated(SessionDto sessionDto);

    InlineKeyboardMarkup returnButtonsToChooseBurnedAndFlamethrower(Long chatId);

    InlineKeyboardMarkup returnButtonsWithTables(List<Table> tables);

    InlineKeyboardMarkup returnButtonsToEndGame();

}
