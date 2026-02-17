package com.vsdata.cordova.plugin;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import org.apache.cordova.*;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

public class SunmiScanner extends CordovaPlugin {
    private static final String TAG = "SunmiScanner";
    public static final int REQUEST_CODE = 1;

    private CallbackContext callbackContext = null;

    @Override
    public void initialize(CordovaInterface cordova, CordovaWebView webView) {
        super.initialize(cordova, webView);
        Log.d(TAG, "Initializing SunmiScanner");
    }

    @Override
    public boolean execute(String action, JSONArray args, final CallbackContext callbackContext) throws JSONException {
        this.callbackContext = callbackContext;

        if ("scan".equals(action)) {
            JSONObject opt = (args != null && args.length() > 0) ? args.optJSONObject(0) : null;
            scan(opt);
            return true;
        }
        return false;
    }

    private void scan(JSONObject opt) {
        // SUNMI scan app intent
        Intent intent = new Intent("com.summi.scan");
        intent.setPackage("com.sunmi.sunmiqrcodescanner");

        // defaults (match SUNMI docs / common settings)
        int ppi = 0x0003;
        boolean showAlbum = false;
        boolean playSound = true;
        boolean playVibrate = false;
        boolean inverseQR = true;
        boolean multiCode = false;
        boolean showSetting = true;

        if (opt != null) {
            ppi = opt.optInt("ppi", ppi);
            showAlbum = opt.optBoolean("showAlbum", showAlbum);
            playSound = opt.optBoolean("playSound", playSound);
            playVibrate = opt.optBoolean("playVibrate", playVibrate);
            inverseQR = opt.optBoolean("inverseQR", inverseQR);
            multiCode = opt.optBoolean("multiCode", multiCode);
            showSetting = opt.optBoolean("showSetting", showSetting);
        }

        intent.putExtra("CURRENT_PPI", ppi);
        intent.putExtra("IS_SHOW_ALBUM", showAlbum);
        intent.putExtra("PLAY_SOUND", playSound);
        intent.putExtra("PLAY_VIBRATE", playVibrate);
        intent.putExtra("IDENTIFY_INVERSE_QR_CODE", inverseQR);
        intent.putExtra("IDENTIFY_MORE_CODE", multiCode);
        intent.putExtra("IS_SHOW_SETTING", showSetting);

        try {
            final CordovaPlugin that = this;
            that.cordova.startActivityForResult(that, intent, REQUEST_CODE);
        } catch (ActivityNotFoundException e) {
            Log.e(TAG, "SUNMI scanner app not found", e);
            if (callbackContext != null) callbackContext.error("SCAN_APP_NOT_FOUND");
        } catch (Exception e) {
            Log.e(TAG, "Failed to start scan activity", e);
            if (callbackContext != null) callbackContext.error("START_ACTIVITY_FAILED: " + e.getMessage());
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode != REQUEST_CODE) {
            super.onActivityResult(requestCode, resultCode, data);
            return;
        }

        try {
            if (data == null || data.getExtras() == null) {
                if (callbackContext != null) callbackContext.error("CANCELLED");
                super.onActivityResult(requestCode, resultCode, data);
                return;
            }

            Bundle bundle = data.getExtras();
            Serializable ser = bundle.getSerializable("data");
            if (!(ser instanceof ArrayList)) {
                if (callbackContext != null) callbackContext.error("NO_DATA");
                super.onActivityResult(requestCode, resultCode, data);
                return;
            }

            @SuppressWarnings("unchecked")
            ArrayList<HashMap<String, String>> result = (ArrayList<HashMap<String, String>>) ser;

            JSONArray items = new JSONArray();
            String firstText = null;
            String firstFormat = null;

            for (HashMap<String, String> hm : result) {
                if (hm == null) continue;
                String type = hm.get("TYPE");
                String value = hm.get("VALUE");

                if (value == null) continue;

                if (firstText == null) {
                    firstText = value;
                    firstFormat = type;
                }

                JSONObject one = new JSONObject();
                one.put("text", value);
                one.put("format", type == null ? "" : type);
                items.put(one);

                Log.i(TAG, "TYPE=" + type + " VALUE=" + value);
            }

            if (firstText != null) {
                JSONObject out = new JSONObject();
                out.put("text", firstText);
                out.put("format", firstFormat == null ? "" : firstFormat);
                out.put("items", items);
                if (callbackContext != null) callbackContext.success(out);
            } else {
                if (callbackContext != null) callbackContext.error("EMPTY_RESULT");
            }

        } catch (Exception e) {
            Log.e(TAG, "onActivityResult parse failed", e);
            if (callbackContext != null) callbackContext.error("RESULT_PARSE_FAILED: " + e.getMessage());
        }

        super.onActivityResult(requestCode, resultCode, data);
    }
}
