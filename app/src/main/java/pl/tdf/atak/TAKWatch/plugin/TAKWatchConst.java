package pl.tdf.atak.TAKWatch.plugin;

import java.util.regex.Pattern;

public class TAKWatchConst {

    public static final String DETAILS_META_KEY_MAX_HEART_RATE = "TAKWatchPlugin.maxHeartRate";
    public static final String DETAILS_META_KEY_AVG_HEART_RATE = "TAKWatchPlugin.averageHeartRate";
    public static final String DETAILS_META_KEY_TIME_RANGE = "TAKWatchPlugin.timeRange";
    public static final String DETAILS_META_KEY_LAST_UPDATED = "TAKWatchPlugin.lastUpdated";
    public static final String DETAILS_META_KEY_WATCH_BATTERY = "TAKWatchPlugin.watchBattery";

    public static final String OPEN_PREFERENCES_ACTION = "pl.tdf.atak.TAKWatch.plugin.openPreferences";


    public static final String SPOT_MARKER_TYPE = "b-m-p-s-p-i";
    public static final String ROUTE_TYPE = "b-m-r";

    // Ground atoms of any affiliation, including subtypes such as infantry (a-f-G-U-C-I)
    private static final Pattern GROUND_ATOM = Pattern.compile("a-[fahsnujkpo]-G(-.*)?");

    public static boolean isSupportedType(String type) {
        return type != null
                && (SPOT_MARKER_TYPE.equals(type) || GROUND_ATOM.matcher(type).matches());
    }
}
