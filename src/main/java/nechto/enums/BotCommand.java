package nechto.enums;

import java.util.EnumSet;
import java.util.Optional;
import java.util.regex.Pattern;

import static nechto.enums.Authority.ROLE_ADMIN;
import static nechto.enums.Authority.ROLE_OWNER;

public enum BotCommand {
    CREATE_GAME("^/create_game$", EnumSet.of(ROLE_ADMIN, ROLE_OWNER), BotState.CREATE_GAME),
    CREATE_TABLE("^/create_table$", EnumSet.of(ROLE_ADMIN, ROLE_OWNER), BotState.CREATE_TABLE),
    REGISTER("^/register$", EnumSet.allOf(Authority.class), BotState.START_REGISTRATION),
    START_ADD("^/start\\s+add.*$", EnumSet.allOf(Authority.class), BotState.ADD_USER),
    ADD("^/add_user$", EnumSet.allOf(Authority.class), BotState.ADD_USER_BY_HAND_START),
    START_COUNT("^/count$", EnumSet.of(ROLE_ADMIN, ROLE_OWNER), BotState.COUNT),
    SHOW_RESULTS("^/results_for_a_game$", EnumSet.allOf(Authority.class), BotState.SHOW_RESULTS),
    SHOW_RESULTS_FOR_A_DAY("^/results_for_a_day$", EnumSet.allOf(Authority.class), BotState.SHOW_RESULTS_FOR_A_DAY),
    SHOW_RESULTS_FOR_A_MONTH("^/results_for_a_month$", EnumSet.allOf(Authority.class), BotState.SHOW_RESULTS_FOR_A_MONTH),
    SHOW_RESULTS_FOR_A_QUARTER("^/results_for_a_quarter$", EnumSet.allOf(Authority.class), BotState.SHOW_RESULTS_FOR_A_QUARTER),
    CHANGE_GAME("^/change_game$", EnumSet.of(ROLE_ADMIN, ROLE_OWNER), BotState.CHANGE_GAME),
    MAKE_ADMIN("^/make_admin$", EnumSet.of(ROLE_OWNER), BotState.MAKE_ADMIN_START),
    MAKE_USER("^/make_user$", EnumSet.of(ROLE_OWNER), BotState.MAKE_USER),
    DELETE_PLAYER("^/delete_player$", EnumSet.of(ROLE_ADMIN, ROLE_OWNER), BotState.DELETE_PLAYER),
    BECOME_TABLES_ADMIN("^/become_tables_admin$", EnumSet.of(ROLE_ADMIN, ROLE_OWNER), BotState.BECOME_TABLES_ADMIN),
    GET_QRCODE("^/get_qrcode", EnumSet.of(ROLE_ADMIN, ROLE_OWNER), BotState.GET_QRCODE),
    GIVE_NAME_TO_TABLE("^/give_name_to_table",  EnumSet.of(ROLE_ADMIN, ROLE_OWNER), BotState.GIVE_NAME_TO_TABLE_START);

    private final Pattern pattern;
    private final EnumSet<Authority> allowed;
    private final BotState targetState;

    BotCommand(String regex, EnumSet<Authority> allowed, BotState targetState) {
        this.pattern = Pattern.compile(regex);
        this.allowed = allowed;
        this.targetState = targetState;
    }

    public static Optional<BotCommand> match(String text) {
        if (text == null) {
            return Optional.empty();
        }
        for (var c : values()) {
            if (c.pattern.matcher(text).matches()) {
                return Optional.of(c);
            }
        }
        return Optional.empty();
    }

    public boolean isAllowed(Authority role) { return allowed.contains(role); }

    public BotState state() { return targetState; }

}
