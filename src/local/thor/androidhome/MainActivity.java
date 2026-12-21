package local.thor.androidhome;

import android.app.Activity;
import android.app.ActivityOptions;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.hardware.display.DisplayManager;
import android.os.Bundle;
import android.view.Display;
import android.widget.Toast;

/**
 * Opens Android's own home screen on both screens: Launcher3 Quickstep on the top display
 * and Launcher3's secondary-display launcher (an app grid) on every other display, then closes.
 * Pressing Home (Mjolnir) brings ES-DE and ES-DE Companion back on both screens.
 */
public class MainActivity extends Activity {
    private static final ComponentName QUICKSTEP =
            new ComponentName("com.android.launcher3", "com.android.launcher3.uioverrides.QuickstepLauncher");
    private static final ComponentName SECONDARY =
            new ComponentName("com.android.launcher3", "com.android.launcher3.secondarydisplay.SecondaryDisplayLauncher");

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        DisplayManager dm = (DisplayManager) getSystemService(Context.DISPLAY_SERVICE);
        for (Display d : dm.getDisplays()) {
            if (d.getDisplayId() == Display.DEFAULT_DISPLAY) continue;
            Intent second = new Intent(Intent.ACTION_MAIN)
                    .addCategory(Intent.CATEGORY_SECONDARY_HOME)
                    .setComponent(SECONDARY)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            start(second, d.getDisplayId(), false);
        }
        Intent home = new Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_HOME)
                .setComponent(QUICKSTEP)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        start(home, Display.DEFAULT_DISPLAY, true);
        finish();
    }

    private void start(Intent intent, int displayId, boolean required) {
        try {
            ActivityOptions opts = ActivityOptions.makeBasic();
            opts.setLaunchDisplayId(displayId);
            startActivity(intent, opts.toBundle());
        } catch (Exception first) {
            if (!required) return;
            try {
                startActivity(intent);
            } catch (Exception second) {
                Toast.makeText(this, "Android home screen not found: " + second.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }
}
