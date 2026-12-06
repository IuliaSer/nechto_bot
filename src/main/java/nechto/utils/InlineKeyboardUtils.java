package nechto.utils;

import nechto.dto.UserDto;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static java.lang.String.format;

public class InlineKeyboardUtils {
    public static InlineKeyboardButton createButton(String name, String callBackDataName) {
        var button = new InlineKeyboardButton(name);
        button.setCallbackData(callBackDataName);
        return button;
    }

    public static InlineKeyboardMarkup createInlineKeyboard(List<InlineKeyboardButton>...rows) {
        InlineKeyboardMarkup inlineKeyboardMarkup = new InlineKeyboardMarkup();

        List<List<InlineKeyboardButton>> rowsInLine = new ArrayList<>(Arrays.asList(rows));
        inlineKeyboardMarkup.setKeyboard(rowsInLine);

        return inlineKeyboardMarkup;
    }

    public static InlineKeyboardMarkup createInlineKeyboard(List<List<InlineKeyboardButton>> rows) {
        InlineKeyboardMarkup inlineKeyboardMarkup = new InlineKeyboardMarkup();

        inlineKeyboardMarkup.setKeyboard(rows);

        return inlineKeyboardMarkup;
    }

    public static InlineKeyboardButton createUserButton(UserDto user, String callbackDataName, List<UserDto> selectedUsers) {
        String buttonName = format("%s (%s)", user.getUsername(), user.getName());
        if (selectedUsers != null && !selectedUsers.isEmpty() && selectedUsers.contains(user)) {
            buttonName = format("✅ %s", buttonName);
        }
        return createButton(buttonName, callbackDataName);
    }

    public static InlineKeyboardButton createUserButton(UserDto user, String callbackDataName, UserDto selectedUser) {
//        String buttonName = user.getUsername();
        String buttonName = format("%s (%s)", user.getUsername(), user.getName());

        if (selectedUser != null && selectedUser.equals(user)) {
            buttonName = format("✅ %s", buttonName);
        }
        return createButton(buttonName, callbackDataName);
    }
}
