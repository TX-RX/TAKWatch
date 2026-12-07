package pl.tdf.atak.TAKWatch.heartrate;

import static com.atakmap.coremap.filesystem.FileSystemUtils.*;
import static pl.tdf.atak.TAKWatch.plugin.TAKWatchConst.DETAILS_META_KEY_AVG_HEART_RATE;
import static pl.tdf.atak.TAKWatch.plugin.TAKWatchConst.DETAILS_META_KEY_LAST_UPDATED;
import static pl.tdf.atak.TAKWatch.plugin.TAKWatchConst.DETAILS_META_KEY_MAX_HEART_RATE;
import static pl.tdf.atak.TAKWatch.plugin.TAKWatchConst.DETAILS_META_KEY_TIME_RANGE;
import static pl.tdf.atak.TAKWatch.plugin.TAKWatchConst.DETAILS_META_KEY_WATCH_BATTERY;

import com.atakmap.android.cot.detail.CotDetailHandler;
import com.atakmap.android.maps.MapItem;
import com.atakmap.comms.CommsMapComponent;
import com.atakmap.coremap.cot.event.CotDetail;
import com.atakmap.coremap.cot.event.CotEvent;

public class HeartRateCodHandler extends CotDetailHandler {

    public static final String HEART_RATE_COD_KEY = "HEART_RATE_COD_KEY";

    public HeartRateCodHandler() {
        super(HEART_RATE_COD_KEY);
    }

    @Override
    public CommsMapComponent.ImportResult toItemMetadata(
            MapItem item, CotEvent event, CotDetail detail) {
        String maxHeartRateString = detail.getAttribute(DETAILS_META_KEY_MAX_HEART_RATE);
        String averageHeartRateString = detail.getAttribute(DETAILS_META_KEY_AVG_HEART_RATE);
        String timeRangeString = detail.getAttribute(DETAILS_META_KEY_TIME_RANGE);
        String lastUpdatedString = detail.getAttribute(DETAILS_META_KEY_LAST_UPDATED);
        String watchBatteryString = detail.getAttribute(DETAILS_META_KEY_WATCH_BATTERY);

        if (isEmpty(maxHeartRateString) || isEmpty(averageHeartRateString)) {
            return CommsMapComponent.ImportResult.FAILURE;
        }

        // These values arrive over the network, so do not trust their format
        int maxHeartRate = parse(maxHeartRateString);
        int averageHeartRate = parse(averageHeartRateString);
        int timeRange = parse(timeRangeString);
        int watchBattery = parse(watchBatteryString);

        item.setMetaInteger(DETAILS_META_KEY_MAX_HEART_RATE, maxHeartRate);
        item.setMetaInteger(DETAILS_META_KEY_AVG_HEART_RATE, averageHeartRate);
        item.setMetaInteger(DETAILS_META_KEY_TIME_RANGE, timeRange);
        item.setMetaString(DETAILS_META_KEY_LAST_UPDATED, lastUpdatedString);
        item.setMetaInteger(DETAILS_META_KEY_WATCH_BATTERY, watchBattery);

        return CommsMapComponent.ImportResult.SUCCESS;
    }

    private static int parse(String value) {
        if (value == null) return -1;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    @Override
    public boolean toCotDetail(MapItem item, CotEvent event,
                               CotDetail root) {
        return true;
    }
}
