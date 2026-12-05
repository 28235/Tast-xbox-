package app.xboox.launcher;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;

public class MainActivity extends Activity {
    private HomeView home;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        home = new HomeView(this);
        setContentView(home);
    }

    @Override
    public boolean onKeyDown(int code, KeyEvent event) {
        return home.key(code) || super.onKeyDown(code, event);
    }

    @Override
    public void onBackPressed() {
        if (!home.back() && !getIntent().hasCategory(Intent.CATEGORY_HOME)) super.onBackPressed();
    }

    @Override
    protected void onResume() {
        super.onResume();
        home.reloadApps();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent.hasCategory(Intent.CATEGORY_HOME)) home.goHome();
    }

    @Override
    public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (focused) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        }
    }
}
