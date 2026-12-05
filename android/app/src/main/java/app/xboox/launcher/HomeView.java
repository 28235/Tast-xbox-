package app.xboox.launcher;

import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.provider.Settings;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;

import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** The whole screen is drawn on one view, in a 1280x720 design space. */
class HomeView extends View {
    private static final int ART = 9;
    // Titles offered through cloud gaming; the catalogue changes over time.
    private static final String[] GAMES = {"Forza Horizon 5", "Starfield", "Halo Infinite",
            "Sea of Thieves", "Diablo IV", "Microsoft Flight Simulator", "Grounded", "Gears 5", "Fortnite"};
    private static final int VISIBLE = 9;
    private static final String[] CARDS = {"Xbox Cloud Gaming", "My apps", "System", "Android settings"};
    private static final String[] ROWS = {"Xbox Cloud Gaming", "Controller (Bluetooth)", "System"};
    private static final String[] SIDE = {"System", "Network", "Display & sound", "Apps", "Devices"};
    private static final String[][] TILES = {
            {"About", "Storage", "Date & time", "Language", "Default home app", "All settings"},
            {"Wi-Fi", "Network settings"},
            {"Display", "Sound"},
            {"Installed apps", "Storage"},
            {"Bluetooth", "Keyboard", "Accessibility"}};
    private static final String[][] ACTIONS = {
            {Settings.ACTION_DEVICE_INFO_SETTINGS, Settings.ACTION_INTERNAL_STORAGE_SETTINGS,
                    Settings.ACTION_DATE_SETTINGS, Settings.ACTION_LOCALE_SETTINGS,
                    Settings.ACTION_HOME_SETTINGS, Settings.ACTION_SETTINGS},
            {Settings.ACTION_WIFI_SETTINGS, Settings.ACTION_WIRELESS_SETTINGS},
            {Settings.ACTION_DISPLAY_SETTINGS, Settings.ACTION_SOUND_SETTINGS},
            {Settings.ACTION_APPLICATION_SETTINGS, Settings.ACTION_INTERNAL_STORAGE_SETTINGS},
            {Settings.ACTION_BLUETOOTH_SETTINGS, Settings.ACTION_INPUT_METHOD_SETTINGS,
                    Settings.ACTION_ACCESSIBILITY_SETTINGS}};

    private static final class App {
        String label;
        ComponentName component;
        Bitmap icon;
    }
    private static final int GREEN = 0xFF32C532;
    private static final int GEAR = 4;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final RectF box = new RectF();
    private final Rect crop = new Rect();
    private final Bitmap[] thumbs = new Bitmap[ART];
    private List<App> apps = new ArrayList<>();
    private boolean system, inTiles, loading, showApps;
    private int wanted;
    private int side, tile, first;
    private Bitmap background;
    private int game, card, guideRow;
    private int row = 1; // 0 = top icons, 1 = games, 2 = cards
    private int icon = GEAR;
    private boolean guide;

    private final Runnable clock = new Runnable() {
        @Override
        public void run() {
            invalidate();
            postDelayed(this, 30000);
        }
    };

    HomeView(Context context) {
        super(context);
        for (int i = 0; i < ART; i++) thumbs[i] = load(i, 6);
        background = load(0, 1);
    }

    private Bitmap load(int index, int sample) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sample;
        options.inPreferredConfig = Bitmap.Config.RGB_565;
        try (InputStream in = getContext().getAssets().open("art/" + (index + 1) + ".jpg")) {
            return BitmapFactory.decodeStream(in, null, options);
        } catch (IOException e) {
            return null;
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        post(clock);
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(clock);
        super.onDetachedFromWindow();
    }

    private void select(int index) {
        if (index < first) first = index;
        if (index >= first + VISIBLE) first = index - VISIBLE + 1;
        game = index;
        removeCallbacks(backdrop);
        postDelayed(backdrop, 180);
    }

    private final Runnable backdrop = () -> {
        final int art = game % ART;
        wanted = art;
        new Thread(() -> {
            final Bitmap bitmap = load(art, 1);
            post(() -> {
                if (art != wanted) return;
                background = bitmap;
                invalidate();
            });
        }).start();
    };

    private int count() {
        return showApps ? apps.size() : GAMES.length;
    }

    private void toggleRail() {
        showApps = !showApps;
        row = 1;
        first = 0;
        select(0);
    }

    /** Reads the installed apps off the main thread. */
    void reloadApps() {
        if (loading) return;
        loading = true;
        final Context context = getContext().getApplicationContext();
        new Thread(() -> {
            PackageManager pm = context.getPackageManager();
            List<App> found = new ArrayList<>();
            Set<String> seen = new HashSet<>();
            seen.add(context.getPackageName());
            String[] categories = {Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER};
            for (String category : categories) {
                Intent query = new Intent(Intent.ACTION_MAIN).addCategory(category);
                for (ResolveInfo info : pm.queryIntentActivities(query, 0)) {
                    if (!seen.add(info.activityInfo.packageName)) continue;
                    App app = new App();
                    app.label = String.valueOf(info.loadLabel(pm));
                    app.component = new ComponentName(info.activityInfo.packageName, info.activityInfo.name);
                    app.icon = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888);
                    Drawable drawable = info.loadIcon(pm);
                    drawable.setBounds(0, 0, 96, 96);
                    drawable.draw(new Canvas(app.icon));
                    found.add(app);
                }
            }
            Collections.sort(found, (a, b) -> a.label.compareToIgnoreCase(b.label));
            post(() -> {
                apps = found;
                loading = false;
                if (showApps && game >= apps.size()) {
                    first = 0;
                    select(0);
                }
                invalidate();
            });
        }).start();
    }

    private boolean start(Intent intent) {
        try {
            getContext().startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            return true;
        } catch (ActivityNotFoundException | SecurityException e) {
            return false;
        }
    }

    private void open(Intent intent) {
        if (!start(intent)) Toast.makeText(getContext(), "Not available on this device", Toast.LENGTH_SHORT).show();
    }

    private void openSetting(String action) {
        if (!start(new Intent(action))) open(new Intent(Settings.ACTION_SETTINGS));
    }

    private void openCloud() {
        open(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.xbox.com/play")));
    }

    private void openStore() {
        open(new Intent(Intent.ACTION_VIEW, Uri.parse("market://search?q=games&c=apps")));
    }

    private void openApp() {
        if (game >= apps.size()) return;
        open(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                .setComponent(apps.get(game).component));
    }

    private void openSystem() {
        guide = false;
        system = true;
        inTiles = false;
        side = 0;
        tile = 0;
    }

    private void openGuide() {
        guide = true;
        guideRow = 0;
    }

    private void activate() {
        if (guide) {
            if (guideRow == 0) openCloud();
            else if (guideRow == 1) openSetting(Settings.ACTION_BLUETOOTH_SETTINGS);
            else openSystem();
        } else if (system) {
            if (inTiles) openSetting(ACTIONS[side][tile]);
            else inTiles = true;
        } else if (row == 0) {
            if (icon == 0) row = 1;
            else if (icon == 1) openStore();
            else if (icon == 2) openCloud();
            else if (icon == 3) open(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")));
            else openGuide();
        } else if (row == 1) {
            if (showApps) openApp();
            else openCloud();
        } else {
            if (card == 0) openCloud();
            else if (card == 1) toggleRail();
            else if (card == 2) openSystem();
            else openSetting(Settings.ACTION_SETTINGS);
        }
    }

    /** Called when Home is pressed while the launcher is already showing. */
    void goHome() {
        guide = false;
        system = false;
        if (showApps) toggleRail();
        row = 1;
        invalidate();
    }

    boolean back() {
        if (guide) guide = false;
        else if (system && inTiles) inTiles = false;
        else if (system) system = false;
        else return false;
        invalidate();
        return true;
    }

    boolean key(int code) {
        boolean left = code == KeyEvent.KEYCODE_DPAD_LEFT, right = code == KeyEvent.KEYCODE_DPAD_RIGHT;
        boolean up = code == KeyEvent.KEYCODE_DPAD_UP, down = code == KeyEvent.KEYCODE_DPAD_DOWN;
        boolean ok = code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER
                || code == KeyEvent.KEYCODE_BUTTON_A;
        if (code == KeyEvent.KEYCODE_BUTTON_B) return back();
        if (code == KeyEvent.KEYCODE_MENU) {
            openGuide();
            invalidate();
            return true;
        }
        if (!(left || right || up || down || ok)) return false;
        int step = right ? 1 : left ? -1 : 0;
        if (ok) {
            activate();
        } else if (guide) {
            if (down) guideRow = Math.min(guideRow + 1, ROWS.length - 1);
            if (up) guideRow = Math.max(guideRow - 1, 0);
        } else if (system) {
            int count = TILES[side].length;
            if (!inTiles) {
                if (down) side = Math.min(side + 1, SIDE.length - 1);
                if (up) side = Math.max(side - 1, 0);
                if (right) inTiles = true;
                tile = 0;
            } else {
                if (left && tile % 2 == 0) inTiles = false;
                else if (step != 0) tile = Math.max(0, Math.min(tile + step, count - 1));
                if (down && tile + 2 < count) tile += 2;
                if (up && tile >= 2) tile -= 2;
            }
        } else {
            if (down) row = Math.min(row + 1, 2);
            if (up) row = Math.max(row - 1, 0);
            if (step != 0) {
                if (row == 0) icon = (icon + step + 5) % 5;
                if (row == 1 && count() > 0) select((game + step + count()) % count());
                if (row == 2) card = (card + step + CARDS.length) % CARDS.length;
            }
        }
        invalidate();
        return true;
    }

    private void fill(Canvas c, float l, float t, float r, float b, int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        box.set(l, t, r, b);
        c.drawRoundRect(box, 6, 6, paint);
    }

    private void outline(Canvas c, float l, float t, float r, float b, int color, float width) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(width);
        paint.setColor(color);
        box.set(l, t, r, b);
        c.drawRoundRect(box, 6, 6, paint);
    }

    private void text(Canvas c, String s, float x, float y, float size, int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setTextSize(size);
        paint.setColor(color);
        c.drawText(s, x, y, paint);
    }

    /** Draws a bitmap center-cropped into the rectangle. */
    private void picture(Canvas c, Bitmap bitmap, float l, float t, float r, float b) {
        if (bitmap == null) {
            fill(c, l, t, r, b, 0xFF1A2230);
            return;
        }
        float ratio = (r - l) / (b - t);
        int w = bitmap.getWidth(), h = bitmap.getHeight();
        if (w > h * ratio) w = Math.round(h * ratio);
        else h = Math.round(w / ratio);
        int x = (bitmap.getWidth() - w) / 2, y = (bitmap.getHeight() - h) / 2;
        crop.set(x, y, x + w, y + h);
        box.set(l, t, r, b);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFFFFFFFF);
        c.drawBitmap(bitmap, crop, box, paint);
    }

    /** A title strip along the bottom of a tile, wrapped to at most two lines. */
    private void title(Canvas c, String label, float x, float bottom, float width, float size) {
        paint.setTextSize(size);
        int fit = paint.breakText(label, true, width - 14, null);
        String one = label, two = null;
        if (fit < label.length()) {
            int space = label.lastIndexOf(' ', fit);
            int cut = space > 0 ? space : fit;
            one = label.substring(0, cut);
            two = label.substring(cut).trim();
            two = two.substring(0, paint.breakText(two, true, width - 14, null));
        }
        float height = two == null ? size + 18 : size * 2 + 22;
        fill(c, x, bottom - height, x + width, bottom, 0xD20A0C0F);
        if (two != null) text(c, one, x + 7, bottom - size - 13, size, 0xFFFFFFFF);
        text(c, two == null ? one : two, x + 7, bottom - 9, size, 0xFFFFFFFF);
    }

    private void drawIcon(Canvas c, int i, float x, float y) {
        int white = 0xFFF4F5F6;
        if (i == 0) {
            for (int k = 0; k < 3; k++) fill(c, x - 11 + k * 8, y - 11, x - 8 + k * 8, y + 11, white);
        } else if (i == 1) {
            outline(c, x - 11, y - 6, x + 11, y + 12, white, 2);
            outline(c, x - 5, y - 12, x + 5, y - 1, white, 2);
        } else if (i == 2) {
            outline(c, x - 16, y - 11, x + 16, y + 11, white, 1.5f);
            text(c, "GAME", x - 11, y - 1, 8, white);
            text(c, "PASS", x - 10, y + 8, 8, white);
        } else if (i == 3) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2);
            paint.setColor(white);
            c.drawCircle(x - 2, y - 2, 9, paint);
            c.drawLine(x + 5, y + 5, x + 12, y + 12, paint);
        } else {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2);
            paint.setColor(white);
            c.drawCircle(x, y, 8, paint);
            c.drawCircle(x, y, 3, paint);
            for (int k = 0; k < 8; k++) {
                float dx = (float) Math.cos(k * Math.PI / 4), dy = (float) Math.sin(k * Math.PI / 4);
                c.drawLine(x + dx * 8, y + dy * 8, x + dx * 13, y + dy * 13, paint);
            }
        }
    }

    private float scale() {
        return Math.min(getWidth() / 1280f, getHeight() / 720f);
    }

    @Override
    protected void onDraw(Canvas c) {
        c.drawColor(0xFF070B12);
        float s = scale();
        c.translate((getWidth() - 1280 * s) / 2, (getHeight() - 720 * s) / 2);
        c.scale(s, s);
        if (system) {
            drawSystem(c);
            return;
        }
        picture(c, background, 0, 0, 1280, 720);
        fill(c, -6, -6, 1286, 120, 0x66000000);
        fill(c, -6, 300, 1286, 726, 0x55000000);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF1A8C92);
        c.drawCircle(88, 64, 22, paint);
        text(c, "N", 80, 72, 22, 0xFFFFFFFF);
        text(c, "NewSasquatch", 122, 60, 15, 0xFFFFFFFF);
        text(c, "G  21,337", 122, 80, 13, 0xFFEEEEEE);
        for (int i = 0; i < 5; i++) {
            float x = 516 + i * 62;
            drawIcon(c, i, x, 64);
            if (row == 0 && icon == i) outline(c, x - 23, 41, x + 23, 87, GREEN, 3);
        }
        text(c, new SimpleDateFormat("hh:mm a", Locale.US).format(new Date()), 1135, 70, 16, 0xFFFFFFFF);

        float x = 66;
        if (showApps && apps.isEmpty()) text(c, "Loading apps...", x, 450, 18, 0xFFFFFFFF);
        text(c, showApps ? "My apps" : "Cloud games", 66, 312, 20, 0xFFFFFFFF);
        for (int i = first; i < Math.min(first + VISIBLE, count()); i++) {
            boolean chosen = i == game;
            float w = chosen ? 172 : 109, top = chosen ? 330 : 393, bottom = 502;
            picture(c, thumbs[i % ART], x, top, x + w, bottom);
            String label = showApps ? apps.get(i).label : GAMES[i];
            if (showApps) {
                float size = chosen ? 88 : 64, cx = x + w / 2, cy = chosen ? top + 66 : (top + bottom) / 2;
                picture(c, apps.get(i).icon, cx - size / 2, cy - size / 2, cx + size / 2, cy + size / 2);
            }
            if (chosen || !showApps) title(c, label, x, bottom, w, chosen ? 16 : 12);
            if (chosen && row == 1) outline(c, x - 2, top - 2, x + w + 2, bottom + 2, GREEN, 3);
            x += w + 13;
        }

        for (int i = 0; i < CARDS.length; i++) {
            float l = 66 + i * 292, t = 532, r = l + 272, b = 668;
            picture(c, thumbs[(i * 2 + 1) % ART], l, t, r, b);
            fill(c, l, b - 40, r, b, 0xCC000000);
            text(c, i == 1 && showApps ? "Cloud games" : CARDS[i], l + 14, b - 14, 16, 0xFFFFFFFF);
            if (row == 2 && card == i) outline(c, l - 2, t - 2, r + 2, b + 2, GREEN, 3);
        }

        if (guide) {
            fill(c, -6, -6, 1286, 726, 0xB4000000);
            fill(c, 445, 120, 835, 530, 0xFF1D2025);
            text(c, "NewSasquatch", 475, 172, 21, 0xFFFFFFFF);
            text(c, "Guide", 475, 198, 14, 0xFFC0C3C8);
            for (int i = 0; i < ROWS.length; i++) {
                float t = 230 + i * 74;
                if (i == guideRow) {
                    fill(c, 460, t, 820, t + 64, 0xFF30343A);
                    fill(c, 460, t, 465, t + 64, GREEN);
                }
                text(c, ROWS[i], 485, t + 38, 16, 0xFFF3F4F5);
            }
            text(c, "B  Back", 475, 500, 13, 0xFFAEB3BA);
        }
    }

    private void drawSystem(Canvas c) {
        fill(c, -6, -6, 1286, 726, 0xFF111214);
        fill(c, -6, -6, 340, 726, 0xFF191B1E);
        for (int i = 0; i < SIDE.length; i++) {
            float t = 170 + i * 62;
            if (i == side) fill(c, 48, t, 316, t + 50, inTiles ? 0xFF0B560B : 0xFF107C10);
            text(c, SIDE[i], 70, t + 31, 18, 0xFFF3F4F5);
        }
        text(c, SIDE[side], 390, 112, 44, 0xFFFFFFFF);
        for (int i = 0; i < TILES[side].length; i++) {
            float l = 390 + (i % 2) * 415, t = 170 + (i / 2) * 135;
            fill(c, l, t, l + 395, t + 115, 0xFF24262A);
            drawIcon(c, side == 1 ? 3 : side == 3 ? 1 : 4, l + 48, t + 57);
            text(c, TILES[side][i], l + 90, t + 64, 19, 0xFFF3F4F5);
            if (inTiles && tile == i) outline(c, l - 2, t - 2, l + 397, t + 117, GREEN, 3);
        }
        text(c, "OK  Select      Back  Return", 390, 670, 14, 0xFF9DA2A9);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() != MotionEvent.ACTION_UP) return true;
        float s = scale();
        float x = (e.getX() - (getWidth() - 1280 * s) / 2) / s;
        float y = (e.getY() - (getHeight() - 720 * s) / 2) / s;
        if (guide) {
            if (x < 445 || x > 835 || y < 120 || y > 530) guide = false;
            else if (y >= 230 && y < 230 + ROWS.length * 74) {
                guideRow = (int) ((y - 230) / 74);
                activate();
            }
        } else if (system) {
            if (x < 340 && y >= 170 && y < 170 + SIDE.length * 62) {
                side = (int) ((y - 170) / 62);
                inTiles = false;
                tile = 0;
            } else if (x >= 390 && x < 1220 && y >= 170) {
                int index = (int) ((y - 170) / 135) * 2 + (x >= 805 ? 1 : 0);
                if (index < TILES[side].length) {
                    inTiles = true;
                    tile = index;
                    activate();
                }
            }
        } else if (y < 110 && x > 485 && x < 795) {
            row = 0;
            icon = Math.min((int) ((x - 485) / 62), 4);
            activate();
        } else if (y >= 330 && y <= 502) {
            float left = 66;
            for (int i = first; i < Math.min(first + VISIBLE, count()); i++) {
                float w = i == game ? 172 : 109;
                if (x >= left && x <= left + w) {
                    row = 1;
                    if (i == game) activate();
                    else select(i);
                    break;
                }
                left += w + 13;
            }
        } else if (y >= 532 && y <= 668 && x >= 66 && x < 1214) {
            row = 2;
            card = Math.min((int) ((x - 66) / 292), CARDS.length - 1);
            activate();
        }
        invalidate();
        return true;
    }
}
