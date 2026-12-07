package pl.tdf.atak.TAKWatch;

import static com.garmin.android.connectiq.IQApp.IQAppStatus.INSTALLED;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.util.Log;

import com.garmin.android.connectiq.ConnectIQ;
import com.garmin.android.connectiq.IQApp;
import com.garmin.android.connectiq.IQDevice;
import com.garmin.android.connectiq.exception.InvalidStateException;
import com.garmin.android.connectiq.exception.ServiceUnavailableException;

import java.util.Collections;
import java.util.List;

public class WatchClient {

    private static final String TAG = "TAKWatchWatchClient";
    private static final String COMM_WATCH_ID = "95a20b8f-a30c-47a7-9fc9-1ada1f452ba2";

    private IQApp myApp;
    private IQDevice selectedDevice;
    private static ConnectIQ connectIQ;
    private static ConnectIQ.IQApplicationEventListener mapEventsListener;
    private static boolean isSdkReady = false;
    private final Context context;

    private WatchClient(Context context) {
        this.context = context;
    }

    public static WatchClient initialize(Context context, ConnectIQ.IQApplicationEventListener listener) {
        WatchClient instance = new WatchClient(context);
        mapEventsListener = listener;
        isSdkReady = false;
        connectIQ = ConnectIQ.getInstance(context, ConnectIQ.IQConnectType.WIRELESS);
        // No SDK dialogs: they start an activity that does not exist in ATAK's package
        connectIQ.initialize(context, false, new ConnectIQ.ConnectIQListener() {
            @Override
            public void onSdkReady() {
                Log.d(TAG, "onSdkReady");
                isSdkReady = true;
                instance.reload();
            }

            @Override
            public void onInitializeError(ConnectIQ.IQSdkErrorStatus iqSdkErrorStatus) {
                Log.w(TAG, "SDK initialization error: " + iqSdkErrorStatus);
                isSdkReady = false;
            }

            @Override
            public void onSdkShutDown() {
                Log.d(TAG, "SDK shut down");
                isSdkReady = false;
            }
        });
        return instance;
    }

    public void sendMessageToWatch(List<Object> msg) {
        // Called from map events and timers: without a watch there is simply nothing to do
        if (!isSdkReady || selectedDevice == null || myApp == null) {
            return;
        }
        try {
            Log.d(TAG, "sendMessageToWatch: " + msg.toString());
            connectIQ.sendMessage(selectedDevice, myApp, msg, (iqDevice, iqApp, iqMessageStatus) -> {
                Log.d(TAG, "MessageStatus: " + iqMessageStatus);
            });
        } catch (InvalidStateException | ServiceUnavailableException e) {
            Log.w(TAG, "Unable to send message to the watch", e);
        }
    }

    public List<IQDevice> getDevices() {
        if (!isSdkReady) {
            return Collections.emptyList();
        }
        try {
            List<IQDevice> devices = connectIQ.getConnectedDevices();
            return devices != null ? devices : Collections.<IQDevice>emptyList();
        } catch (InvalidStateException | ServiceUnavailableException e) {
            Log.w(TAG, "Unable to list devices", e);
            return Collections.emptyList();
        }
    }

    public void reload() {
        if (!isSdkReady) {
            return;
        }
        this.unregisterEvents();
        selectedDevice = null;
        myApp = null;

        this.initializeDevice();
        this.initializeApp();
        this.registerForAppEvents(mapEventsListener);
    }

    public void cleanup() {
        this.unregisterEvents();
        this.shutDown();
        isSdkReady = false;
    }

    private void unregisterEvents() {
        try {
            connectIQ.unregisterAllForEvents();
        } catch (InvalidStateException e) {
            // do nothing
        }
    }

    private void shutDown() {
        try {
            connectIQ.shutdown(context);
        } catch (InvalidStateException e) {
            // do nothing
        }
    }

    private SharedPreferences getSharedPref() {
        return PreferenceManager.getDefaultSharedPreferences(this.context);
    }

    private void initializeDevice() {
        String deviceNameFromPreferences = getSharedPref().getString(PreferenceKeys.PREFERENCE_KEY_DEVICE_NAME, null);
        Log.d(TAG, "Value from preferences: " + deviceNameFromPreferences);

        if (deviceNameFromPreferences != null) {
            for (IQDevice d : this.getDevices()) {
                Log.d(TAG, "Lookup of: '" + d.getFriendlyName() + "' vs '" + deviceNameFromPreferences + "'");
                if (d.getFriendlyName().equals(deviceNameFromPreferences)) {
                    selectedDevice = d;
                    Log.d(TAG, "Device matched with preferences selection: " + selectedDevice.getFriendlyName());
                    return;
                }
            }
            Log.d(TAG, "No device found for name: " + deviceNameFromPreferences);
        }
    }

    private void initializeApp() {
        if (selectedDevice == null) {
            Log.d(TAG, "No devices selected in the preferences - skipping connectIQ initialization");
            return;
        }
        try {
            connectIQ.registerForDeviceEvents(selectedDevice, (iqDevice, iqDeviceStatus) -> {
                Log.d(TAG, "Inside registerForDeviceEvents ");
                Log.d(TAG, "DEVICE: " + iqDeviceStatus.toString());
            });

            myApp = new IQApp(COMM_WATCH_ID);

            boolean openApp = getSharedPref().getBoolean(PreferenceKeys.PREFERENCE_KEY_AUTOLAUNCH, false);

            if (openApp) {
                connectIQ.openApplication(selectedDevice, myApp, (iqDevice, iqApp, iqOpenApplicationStatus) -> Log.d(TAG, "openApplication " + iqDevice.getFriendlyName() + ":" + iqApp.getApplicationId() + ":" + iqOpenApplicationStatus));
            }

            connectIQ.getApplicationInfo(COMM_WATCH_ID, selectedDevice, new ConnectIQ.IQApplicationInfoListener() {
                @Override
                public void onApplicationInfoReceived(IQApp app) {
                    if (app != null && app.getStatus() == INSTALLED) {
                        Log.d(TAG, "Version:" + app.version());
                    }
                }

                @Override
                public void onApplicationNotInstalled(String s) {
                    Log.d(TAG, "Missing Application, Corresponding IQ application not installed");
                }
            });
        } catch (InvalidStateException | ServiceUnavailableException e) {
            Log.w(TAG, "Unable to initialize the watch application", e);
        }

    }

    private void registerForAppEvents(ConnectIQ.IQApplicationEventListener listener) {
        Log.d(TAG, "registerForAppEvents");
        try {
            if (selectedDevice == null || myApp == null) {
                Log.d(TAG, "Devices not initialized");
                return;
            }
            connectIQ.registerForAppEvents(selectedDevice, myApp, listener);
        } catch (InvalidStateException | ServiceUnavailableException e) {
            Log.w(TAG, "Unable to register for watch messages", e);
        }
    }
}
