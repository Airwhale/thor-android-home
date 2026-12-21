package local.thor.androidhome;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.ActivityOptions;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

/**
 * ES-DE launches RetroArch games through this activity (custom es_find_rules.xml rule "RETROARCH").
 *
 * RetroArch 1.22 quits instead of switching when it is sent a different game while it is still
 * open in the background, so the first launch bounced back to ES-DE and only the second worked.
 * This closes a background RetroArch first, then forwards ES-DE's intent unchanged.
 * As a safety net, if this (invisible) activity is back in front 1.5 s later, RetroArch did not stay
 * up, so the intent is sent once more. It is not re-sent while RetroArch is in front: a second
 * launch while a game is loading crashed MAME 2010 (found by the quality sweep, 2026-12-20).
 */
public class RetroArchLaunch extends Activity {
    private static final String TAG = "ThorRetroArchLaunch";
    static final String RA_PACKAGE = "com.retroarch.aarch64";
    private static final ComponentName RA =
            new ComponentName(RA_PACKAGE, "com.retroarch.browser.retroactivity.RetroActivityFuture");

    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean inFront;

    @Override
    protected void onResume() {
        super.onResume();
        inFront = true;
    }

    @Override
    protected void onPause() {
        super.onPause();
        inFront = false;
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        final Intent out = new Intent(getIntent());
        out.setComponent(RA);
        out.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        // ES-DE builds RetroArch's paths from the package it launches (%ANDROIDPACKAGE%), which is this
        // app, so .../local.thor.androidhome/cores/... must become .../com.retroarch.aarch64/cores/...
        Bundle extras = out.getExtras();
        if (extras != null) {
            for (String key : extras.keySet()) {
                Object v = extras.get(key);
                if (v instanceof String && ((String) v).contains(getPackageName())) {
                    String fixed = ((String) v).replace(getPackageName(), RA_PACKAGE);
                    out.putExtra(key, fixed);
                    Log.i(TAG, key + " -> " + fixed);
                }
            }
        }
        final int display = getWindowManager().getDefaultDisplay().getDisplayId();

        ActivityManager am = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        am.killBackgroundProcesses(RA_PACKAGE);
        Log.i(TAG, "closed background RetroArch, launching " + out.getStringExtra("ROM"));

        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                launch(out, display);
            }
        }, 300);
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (inFront) {
                    Log.i(TAG, "RetroArch is not in front after 1.5 s, sending the game again");
                    launch(out, display);
                } else {
                    Log.i(TAG, "RetroArch is in front, not re-sending");
                }
                finish();
                overridePendingTransition(0, 0);
            }
        }, 1800);
    }

    private void launch(Intent out, int display) {
        try {
            ActivityOptions opts = ActivityOptions.makeBasic();
            opts.setLaunchDisplayId(display);
            startActivity(out, opts.toBundle());
        } catch (Exception e) {
            Log.w(TAG, "display launch failed, retrying plain", e);
            try {
                startActivity(out);
            } catch (Exception e2) {
                Log.e(TAG, "RetroArch launch failed", e2);
            }
        }
    }
}
