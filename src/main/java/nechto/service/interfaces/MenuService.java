package nechto.service.interfaces;

import nechto.enums.Authority;

public interface MenuService {
    void refreshCommands(long userId, Authority authority);
}
