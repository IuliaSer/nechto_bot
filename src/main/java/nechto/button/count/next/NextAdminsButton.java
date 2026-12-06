 package nechto.button.count.next;

 import lombok.RequiredArgsConstructor;
 import nechto.button.Button;
 import nechto.cache.SessionCache;
 import nechto.dto.SessionDto;
 import nechto.dto.UserDto;
 import nechto.enums.Authority;
 import nechto.service.interfaces.MenuService;
 import nechto.service.interfaces.UserService;
 import org.springframework.stereotype.Component;
 import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
 import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

 import static nechto.enums.Button.NEXT_ADMINS_BUTTON;
 import static nechto.utils.BotUtils.getSendMessage;

 @RequiredArgsConstructor
@Component
public class NextAdminsButton implements Button {
    private final SessionCache sessionCache;
     private final UserService userService;
     private final MenuService menuService;

    public nechto.enums.Button getButton() {
        return NEXT_ADMINS_BUTTON;
    };

    @Override
    public BotApiMethod<?> onButtonPressed(CallbackQuery callbackQuery, Long userId) {
        SessionDto sessionDto = sessionCache.get(userId);
        for (UserDto userDto: sessionDto.getSelectedUsers()) {
            userService.makeUser(userDto.getId());
            menuService.refreshCommands(userDto.getId(), Authority.ROLE_USER);
        }
        sessionDto.getSelectedUsers().clear();
        sessionDto.getCurrentUsers().clear();
        return getSendMessage(userId, "У выбранных пользователей теперь отсутствуют права админа"); //можно ники добавить

    }

}
