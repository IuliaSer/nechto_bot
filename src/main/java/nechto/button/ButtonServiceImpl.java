package nechto.button;

import lombok.RequiredArgsConstructor;
import nechto.cache.ButtonsActivityCache;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import static nechto.enums.Button.PICKED_USER_BUTTON;

@RequiredArgsConstructor
@Component
public class ButtonServiceImpl implements ButtonService {
    private final ButtonsActivityCache buttonsActivityCache;

    @Override
    public boolean isActive(String buttonName) {
        if (buttonsActivityCache.get(buttonName) != null && !buttonsActivityCache.get(buttonName)) {
            return false;
        }
        return true;
    }

    @Override
    public void deactivateButtons(String... names) {
        for (String buttonToInactivate: names) {
            buttonsActivityCache.put(buttonToInactivate, false);
        }
    }

    @Override
    public void putButtonsToButtonCache(String... buttons) {
        for (String button: buttons) {
            buttonsActivityCache.put(button, true);
        }
    }

    @Override
    public void deactivateAllPickedUserButtons(CallbackQuery callbackQuery) {
        buttonsActivityCache.getMap().keySet().stream()
                .filter(b -> b.startsWith(PICKED_USER_BUTTON.name()))
                .forEach(b -> buttonsActivityCache.put(b, false));
    }

    @Override
    public void clearCache() {
        buttonsActivityCache.getMap().clear();
    }
}
