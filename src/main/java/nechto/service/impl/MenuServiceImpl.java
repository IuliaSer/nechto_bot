package nechto.service.impl;

import lombok.RequiredArgsConstructor;
import nechto.enums.Authority;
import nechto.service.interfaces.MenuService;
import nechto.service.interfaces.TelegramFeignClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.commands.SetMyCommands;
import org.telegram.telegrambots.meta.api.objects.commands.BotCommand;
import org.telegram.telegrambots.meta.api.objects.commands.scope.BotCommandScopeChat;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MenuServiceImpl implements MenuService {

  @Value("${telegram.bot.token}")
  private String token;

  private static final List<BotCommand> COMMON = List.of(
          cmd("/results_for_a_game", "показать результаты за последнюю игру"),
          cmd("/results_for_a_day", "показать результаты за день"),
          cmd("/results_for_a_month", "показать результаты за месяц"),
          cmd("/results_for_a_quarter", "показать результаты за квартал")
  );

  private static final List<BotCommand> USER_ONLY = List.of(
          cmd("/register", "зарегистрироваться")
  );

  private static final List<BotCommand> ADMIN_CORE = List.of(
          cmd("/create_table", "создать стол"),
          cmd("/create_game", "создать игру"),
          cmd("/get_qrcode", "получить qr стола"),
          cmd("/count", "посчитать очки"),
          cmd("/change_game", "изменить последнюю игру"),
          cmd("/become_tables_admin", "стать админом этого стола"),
          cmd("/delete_player", "убрать игрока из стола"),
          cmd("/give_name_to_table", "изменить название стола"),
          cmd("/add_user", "добавить пользователя за стол")
  );

  private static final List<BotCommand> OWNER_ONLY = List.of(
          cmd("/make_admin", "сделать пользователя админом"),
          cmd("/make_user", "забрать права админа")
  );

  private static final Map<Authority, List<BotCommand>> MENU = Map.of(
          Authority.ROLE_USER,  concat(USER_ONLY, COMMON),
          Authority.ROLE_ADMIN, concat(ADMIN_CORE, COMMON),
          Authority.ROLE_OWNER, concat(ADMIN_CORE, COMMON, OWNER_ONLY)
  );

  private static BotCommand cmd(String c, String d) {
    return new BotCommand(c, d);
  }

  private static List<BotCommand> concat(List<BotCommand>... parts) {
    return java.util.Arrays.stream(parts).flatMap(List::stream).toList();
  }

  private final TelegramFeignClient telegram;

  @Override
  public void refreshCommands(long userId, Authority authority) {
    telegram.setMyCommands(token,
            SetMyCommands.builder()
            .commands(MENU.getOrDefault(authority, List.of()))
            .scope(new BotCommandScopeChat(String.valueOf(userId)))
            .build());
  }
}

