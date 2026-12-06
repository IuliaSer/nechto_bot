package nechto.button.picked;

import lombok.RequiredArgsConstructor;
import nechto.button.Button;
import nechto.cache.SessionCache;
import nechto.mappers.UserMapper;
import nechto.service.interfaces.UserService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static nechto.enums.Button.PICKED_USER_BUTTON;

@RequiredArgsConstructor
@Component
public abstract class PickedUserButton implements Button {
    private final SessionCache sessionCache;
    private final UserService userService;
    private final UserMapper userMapper;

    @Override
    public nechto.enums.Button getButton() {
        return PICKED_USER_BUTTON;
    }

    @Override
    public BotApiMethod<?> onButtonPressed(CallbackQuery callbackQuery, Long adminId) {
        String buttonName = callbackQuery.getData();
        long userIdToCount = 0;

        Matcher matcher = Pattern.compile("\\d+").matcher(buttonName);

        if (matcher.find()) {
            userIdToCount = Long.parseLong(matcher.group()); //isklyuchenie
        } else {
            throw new RuntimeException("Кнопка не содержит userId");
        }
        sessionCache.get(adminId).getSelectedUsers().add(userMapper.convertToUserDto(userService.findById(userIdToCount)));
        return null;
    }
}
