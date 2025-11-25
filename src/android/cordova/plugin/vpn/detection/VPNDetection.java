package cordova.plugin.vpn.detection;

import org.apache.cordova.CordovaPlugin;
import org.apache.cordova.CallbackContext;
import org.json.JSONArray;
import org.json.JSONException;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.content.Context;
import android.util.Log;

public class VPNDetection extends CordovaPlugin {
    
    private static final String TAG = "VPNDetection";

    @Override
    public boolean execute(String action, JSONArray args, CallbackContext callbackContext) throws JSONException {
        Log.d(TAG, "Plugin called with action: " + action);
        
        if (action.equals("detectActiveVPN")) {
            cordova.getThreadPool().execute(new Runnable() {
                public void run() {
                    detectActiveVPN(callbackContext);
                }
            });
            return true;
        }
        return false;
    }

    private boolean isVPNActive() {
        try {
            Log.d(TAG, "Checking VPN status...");
            
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) {
                Log.d(TAG, "Android version too old for VPN detection");
                return false;
            }

            ConnectivityManager cm = (ConnectivityManager) cordova.getActivity()
                    .getSystemService(Context.CONNECTIVITY_SERVICE);
            
            if (cm == null) {
                Log.e(TAG, "ConnectivityManager is null");
                return false;
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Network activeNetwork = cm.getActiveNetwork();
                if (activeNetwork != null) {
                    NetworkCapabilities caps = cm.getNetworkCapabilities(activeNetwork);
                    if (caps != null) {
                        boolean hasVPN = caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN);
                        Log.d(TAG, "Active network has VPN transport: " + hasVPN);
                        if (hasVPN) {
                            return true;
                        }
                    }
                }
            }

            // Check all networks
            Network[] networks = cm.getAllNetworks();
            Log.d(TAG, "Checking " + networks.length + " networks");
            
            for (Network network : networks) {
                NetworkCapabilities caps = cm.getNetworkCapabilities(network);
                if (caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) {
                    Log.d(TAG, "VPN detected in network capabilities");
                    return true;
                }
            }

            Log.d(TAG, "No VPN detected");
            return false;
            
        } catch (Exception e) {
            Log.e(TAG, "Error checking VPN: " + e.getMessage(), e);
            return false; // Changed from true to false
        }
    }

    private void detectActiveVPN(CallbackContext callbackContext) {
        try {
            boolean vpnActive = isVPNActive();
            Log.d(TAG, "VPN Active: " + vpnActive);
            
            if (vpnActive) {
                callbackContext.success("ACTIVEVPN");
            } else {
                callbackContext.success("INACTIVEVPN");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in detectActiveVPN: " + e.getMessage(), e);
            callbackContext.error("ERROR: " + e.getMessage());
        }
    }
}