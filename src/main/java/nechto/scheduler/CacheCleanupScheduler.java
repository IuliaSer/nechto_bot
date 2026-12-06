package nechto.scheduler;

import lombok.RequiredArgsConstructor;
import nechto.cache.BotStateCache;
import nechto.cache.ButtonsActivityCache;
import nechto.cache.SessionCache;
import nechto.cache.TableAdminCache;
import nechto.cache.TableQrCodeCache;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CacheCleanupScheduler {

    private final ButtonsActivityCache buttonsActivityCache;
    private final SessionCache sessionCache;
    private final TableAdminCache tableAdminCache;
    private final TableQrCodeCache tableQrCodeCache;
    private final BotStateCache botStateCache;

    @Scheduled(cron = "0 0 12 * * MON", zone = "Europe/Moscow")
    public void clearCache() {
        buttonsActivityCache.clear();
        sessionCache.clear();
        tableAdminCache.clear();
        tableQrCodeCache.clear();
        botStateCache.clear();
    }
}