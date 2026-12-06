 package nechto.button.count.next;

 import lombok.RequiredArgsConstructor;
 import lombok.extern.slf4j.Slf4j;
 import nechto.button.Button;
 import nechto.cache.SessionCache;
 import nechto.cache.TableAdminCache;
 import nechto.dto.SessionDto;
 import nechto.dto.UserDto;
 import nechto.entity.Table;
 import nechto.repository.ScoresRepository;
 import nechto.service.interfaces.ScoresService;
 import nechto.service.interfaces.TableService;
 import nechto.service.interfaces.UserService;
 import org.springframework.stereotype.Component;
 import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
 import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

 import static nechto.enums.Button.NEXT_DELETE_USER_BUTTON;
 import static nechto.utils.BotUtils.getSendMessage;

 @Slf4j
 @RequiredArgsConstructor
@Component
public class NextUsersToDeleteButton implements Button {
    private final SessionCache sessionCache;
    private final TableService tableService;
    private final TableAdminCache tableAdminCache;
    private final UserService userService;
    private final ScoresService scoresService;
     private final ScoresRepository scoresRepository;

    public nechto.enums.Button getButton() {
        return NEXT_DELETE_USER_BUTTON;
    };

    @Override
    public BotApiMethod<?> onButtonPressed(CallbackQuery callbackQuery, Long userId) {
        SessionDto sessionDto = sessionCache.get(userId);
        long tableId = tableAdminCache.get(userId);
        Table table = tableService.findById(tableId);

        for(UserDto userDto: sessionDto.getSelectedUsers()) {
            table.getCurrentUsers().remove(userService.findById(userDto.getId()));
//            if (!sessionDto.isGameIsFinished()) {
//                int deleted = scoresService.deleteByUserIdAndGameId(1667288269L, 85L);
                int deleted = scoresService.deleteByUserIdAndGameId(userDto.getId(), sessionDto.getGameId());
                log.info("Удалено строк Scores: {}", deleted);
//            }
        }
        tableService.save(table);

        sessionDto.getSelectedUsers().clear();
        return getSendMessage(userId, "Выбранные пользователи удалены из последующих игр"); //можно ники добавить
    }

}
