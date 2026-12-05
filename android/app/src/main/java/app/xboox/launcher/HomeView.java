package app.xboox.launcher;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;

import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** The whole screen is drawn on one view, in a 1280x720 design space. */
class HomeView extends View {
    private static final String[] GAMES = {"Starfield", "Fortnite", "Diablo IV", "Assassin's Creed",
            "Ghostwire", "Forza Motorsport", "Minecraft", "Disney+", "Party Animals"};
    private static final String[] CARDS = {"Browse your games", "Customize your Home",
            "Forza Horizon 5", "Play like a Pro"};
    private static final String[] ROWS = {"Sign in with Microsoft", "Sign out", "Controller", "Settings"};
    private static final int GREEN = 0xFF32C532;
    private static final int GEAR = 4;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final RectF box = new RectF();
    private final Rect crop = new Rect();
    private final Bitmap[] thumbs = new Bitmap[GAMES.length];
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
        for (int i = 0; i < GAMES.length; i++) thumbs[i] = load(i, 4);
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
        if (index == game) return;
        game = index;
        background = load(index, 1);
    }

    boolean closeGuide() {
        if (!guide) return false;
        guide = false;
        invalidate();
        return true;
    }

    boolean key(int code) {
        boolean left = code == KeyEvent.KEYCODE_DPAD_LEFT, right = code == KeyEvent.KEYCODE_DPAD_RIGHT;
        boolean up = code == KeyEvent.KEYCODE_DPAD_UP, down = code == KeyEvent.KEYCODE_DPAD_DOWN;
        boolean ok = code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER
                || code == KeyEvent.KEYCODE_BUTTON_A;
        if (code == KeyEvent.KEYCODE_BUTTON_B) return closeGuide();
        if (!(left || right || up || down || ok)) return false;
        int step = right ? 1 : left ? -1 : 0;
        if (guide) {
            if (down) guideRow = Math.min(guideRow + 1, ROWS.length - 1);
            if (up) guideRow = Math.max(guideRow - 1, 0);
        } else {
            if (down) row = Math.min(row + 1, 2);
            if (up) row = Math.max(row - 1, 0);
            if (step != 0) {
                if (row == 0) icon = (icon + step + 5) % 5;
                if (row == 1) select((game + step + GAMES.length) % GAMES.length);
                if (row == 2) card = (card + step + CARDS.length) % CARDS.length;
            }
            if (ok && row == 0 && icon == GEAR) {
                guide = true;
                guideRow = 0;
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
        for (int i = 0; i < GAMES.length; i++) {
            boolean chosen = i == game;
            float w = chosen ? 172 : 109, top = chosen ? 330 : 393, bottom = 502;
            picture(c, thumbs[i], x, top, x + w, bottom);
            if (chosen) {
                fill(c, x, bottom - 36, x + w, bottom, 0xD20A0C0F);
                text(c, GAMES[i], x + 9, bottom - 13, 16, 0xFFFFFFFF);
                if (row == 1) outline(c, x - 2, top - 2, x + w + 2, bottom + 2, GREEN, 3);
            }
            x += w + 13;
        }

        for (int i = 0; i < CARDS.length; i++) {
            float l = 66 + i * 292, t = 532, r = l + 272, b = 668;
            picture(c, thumbs[(i * 2 + 1) % GAMES.length], l, t, r, b);
            fill(c, l, b - 40, r, b, 0xCC000000);
            text(c, CARDS[i], l + 14, b - 14, 16, 0xFFFFFFFF);
            if (row == 2 && card == i) outline(c, l - 2, t - 2, r + 2, b + 2, GREEN, 3);
        }

        if (guide) {
            fill(c, -6, -6, 1286, 726, 0xB4000000);
            fill(c, 445, 120, 835, 600, 0xFF1D2025);
            text(c, "NewSasquatch", 475, 172, 21, 0xFFFFFFFF);
            text(c, "Account & profile", 475, 198, 14, 0xFFC0C3C8);
            for (int i = 0; i < ROWS.length; i++) {
                float t = 230 + i * 74;
                if (i == guideRow) {
                    fill(c, 460, t, 820, t + 64, 0xFF30343A);
                    fill(c, 460, t, 465, t + 64, GREEN);
                }
                text(c, ROWS[i], 485, t + 38, 16, 0xFFF3F4F5);
            }
            text(c, "B  Back", 475, 575, 13, 0xFFAEB3BA);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() != MotionEvent.ACTION_UP) return true;
        float s = scale();
        float x = (e.getX() - (getWidth() - 1280 * s) / 2) / s;
        float y = (e.getY() - (getHeight() - 720 * s) / 2) / s;
        if (guide) {
            if (x < 445 || x > 835 || y < 120 || y > 600) guide = false;
        } else if (y < 110 && x > 733 && x < 795) {
            guide = true;
            guideRow = 0;
        } else if (y >= 330 && y <= 502) {
            float left = 66;
            for (int i = 0; i < GAMES.length; i++) {
                float w = i == game ? 172 : 109;
                if (x >= left && x <= left + w) {
                    row = 1;
                    select(i);
                    break;
                }
                left += w + 13;
            }
        } else if (y >= 532 && y <= 668 && x >= 66 && x < 1214) {
            row = 2;
            card = Math.min((int) ((x - 66) / 292), CARDS.length - 1);
        }
        invalidate();
        return true;
    }
}
