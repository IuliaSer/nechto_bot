package nechto.botstate;

import lombok.RequiredArgsConstructor;
import nechto.dto.UserDto;
import nechto.enums.Authority;
import nechto.service.interfaces.MenuService;
import nechto.service.interfaces.UserService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;

import static java.lang.String.format;
import static nechto.enums.BotState.MAKE_ADMIN;
import static nechto.utils.BotUtils.getSendMessage;

@Component
@RequiredArgsConstructor
public class MakeAdmin implements BotState {
    private final UserService userService;
    private final MenuService menuService;

    @Override
    public nechto.enums.BotState getBotState() {
        return MAKE_ADMIN;
    }

    @Override
    public BotApiMethod<?> process(Message message) {
        long userId = message.getFrom().getId();
        String messageText = message.getText();
        UserDto userDto = userService.findByUsernameOrThrow(messageText);
        long userIdToMakeAdmin = userDto.getId();
        userService.makeAdmin(userIdToMakeAdmin);
        menuService.refreshCommands(userIdToMakeAdmin, Authority.ROLE_ADMIN);
        return getSendMessage(userId, format("Пользователь %s теперь является админом", messageText));
    }
}
