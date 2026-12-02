package org.acivllas.morskoyboy.client.map;

import org.acivllas.morskoyboy.network.map.MapPlayerDTO;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class MapClientData {
    public static final Map<UUID, MapPlayerDTO> MAP_PLAYERS = new ConcurrentHashMap<>();

    public static org.acivllas.morskoyboy.network.map.OilMapPacket oil;

    public static boolean isMapOpen = false;
    public static float mapTransition = 0.0f;

    public static double mapScale = 8.0;      // Оптимальный начальный масштаб для 4K
    public static int mapCenterX = 0;
    public static int mapCenterZ = 0;
    public static int mapSizeBlocks = 3967;   // 4000 блоков
    public static String currentMapImage = "map1";

    public static void zoomMap(double delta) {
        double zoomFactor = 1.25;
        // Лимит отдаления под 4000 блоков (позволяет увидеть весь масштаб 4000x4000)
        double maxScaleLimit = Math.max(64.0, (double) mapSizeBlocks / 35.0);
        double minScaleLimit = 0.5;

        if (delta > 0) {
            mapScale = Math.max(minScaleLimit, mapScale / zoomFactor);
        } else {
            mapScale = Math.min(maxScaleLimit, mapScale * zoomFactor);
        }
    }
}