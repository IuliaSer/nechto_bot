package nechto.scheduler;

import lombok.RequiredArgsConstructor;
import nechto.cache.BotStateCache;
import nechto.cache.ButtonsCache;
import nechto.cache.ScoresStateCache;
import nechto.cache.TableAdminCache;
import nechto.cache.TableQrCodeCache;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CacheCleanupScheduler {

    private final ButtonsCache buttonsCache;
    private final ScoresStateCache scoresStateCache;
    private final TableAdminCache tableAdminCache;
    private final TableQrCodeCache tableQrCodeCache;
    private final BotStateCache botStateCache;

    @Scheduled(cron = "0 0 12 * * MON", zone = "Europe/Moscow")
    public void clearCache() {
        buttonsCache.clear();
        scoresStateCache.clear();
        tableAdminCache.clear();
        tableQrCodeCache.clear();
        botStateCache.clear();
    }
}