package com.keymotion.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.View;

public class IdleMascotView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pixelPaint = new Paint();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private float phase;
    private boolean active = true;
    private ThemeStore.KeyTheme theme;

    private static final String[] EXPLORER = {
            "....####....",
            "...#OOO#....",
            "...#OWO#....",
            "...##O##....",
            "....OO......",
            "...#OOO#.....",
            "..#OOOOO#....",
            "..#O#O#O#....",
            "...#O#O#.....",
            "...#O#O#.....",
            "..##...##....",
            "..##...##...."
    };

    private static final String[] ICE_BOT = {
            "...######...",
            "..#BBBBBB#..",
            ".#BBWWWWBB#.",
            ".#BWWWWWWB#.",
            ".#BBBBBBBB#.",
            ".##B#BB#B##.",
            "...#BBBB#...",
            "..#BBBBBB#..",
            ".#BBBBBBBB#.",
            ".#BB#BB#BB#.",
            "..##....##...",
            "..##....##..."
    };

    private static final String[] SNOW_PAL = {
            "....####....",
            "...#CCCC#...",
            "..#CWWWWC#..",
            "..#CWWWWC#..",
            ".##CCCCCC##.",
            ".#CC#CC#CC#.",
            ".#CCCCCCCC#.",
            "..#CCCCCC#..",
            "...#C##C#....",
            "...#C##C#....",
            "..##....##...",
            "..##....##..."
    };

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            if (active) {
                phase += 0.016f;
                postInvalidateOnAnimation();
                handler.postDelayed(this, 16);
            }
        }
    };

    public IdleMascotView(Context context) {
        super(context);
        init(context);
    }

    public IdleMascotView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        theme = ThemeStore.get(context);
    }

    public void setTheme(ThemeStore.KeyTheme nextTheme) {
        theme = nextTheme;
        invalidate();
    }

    public void setActive(boolean isActive) {
        if (active == isActive) return;
        active = isActive;
        animate().cancel();
        if (isActive) {
            setAlpha(0f);
            animate().alpha(1f).setDuration(280L).start();
        } else {
            setAlpha(0f);
        }
        handler.removeCallbacks(ticker);
        if (isActive) handler.post(ticker);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (active) handler.post(ticker);
    }

    @Override
    protected void onDetachedFromWindow() {
        handler.removeCallbacks(ticker);
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!active || getWidth() == 0 || getHeight() == 0) return;

        float density = getResources().getDisplayMetrics().density;
        canvas.save();
        canvas.scale(density, density);
        float width = getWidth() / density;
        float height = getHeight() / density;
        drawIcePanel(canvas, width, height);
        drawCracks(canvas, width, height);
        drawSnow(canvas, width, height);
        drawMovingCharacters(canvas, width, height);
        drawMessage(canvas, width, height);
        canvas.restore();
    }

    private void drawMovingCharacters(Canvas canvas, float width, float height) {
        String[][] sprites = {EXPLORER, SNOW_PAL, ICE_BOT};
        float track = width + 72f;
        float[] speeds = {25f, 21f, 23f};
        for (int i = 0; i < sprites.length; i++) {
            float x = (phase * speeds[i] + i * track / sprites.length + 36f) % track - 36f;
            float bob = (float) Math.sin(phase * 7f + i * 1.7f) * 1.7f;
            float y = height * 0.40f + bob;
            drawSnowTrail(canvas, x + 17f, y + 38f, phase + i);
            drawPixelCharacter(canvas, sprites[i], x, y, 3.0f, i);
        }
    }

    private void drawSnowTrail(Canvas canvas, float x, float y, float offset) {
        paint.setColor(0x99FFFFFF);
        for (int i = 0; i < 3; i++) {
            float drift = (phase * (11f + i * 3f) + offset * 9f) % 18f;
            float size = 0.7f + i * 0.25f;
            canvas.drawCircle(x - drift, y + (float) Math.sin(phase * 4f + i) * 1.8f,
                    size, paint);
        }
    }

    private void drawIcePanel(Canvas canvas, float width, float height) {
        RectF panel = new RectF(2.5f, 3f, width - 2.5f, height - 3f);

        paint.setShader(null);
        paint.setColor(0x224A9AC8);
        paint.setShadowLayer(7f, 0f, 2f, 0x455487A5);
        canvas.drawRoundRect(panel, 28f, 28f, paint);
        paint.clearShadowLayer();

        paint.setShader(new LinearGradient(
                0f, panel.top, 0f, panel.bottom,
                new int[]{0xFFE6F7FF, 0xFFC9ECFF, 0xFFB4E2FA},
                null, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(panel, 28f, 28f, paint);
        paint.setShader(null);

        paint.setColor(0x20FFFFFF);
        canvas.drawRoundRect(new RectF(panel.left + 5f, panel.top + 5f,
                panel.right - 5f, panel.bottom * 0.53f), 23f, 23f, paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.6f);
        paint.setColor(0xFF72BDEB);
        canvas.drawRoundRect(panel, 28f, 28f, paint);
        paint.setStrokeWidth(0.8f);
        paint.setColor(0xDFFFFFFF);
        canvas.drawRoundRect(new RectF(panel.left + 3f, panel.top + 3f,
                panel.right - 3f, panel.bottom - 3f), 25f, 25f, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawCracks(Canvas canvas, float width, float height) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);

        Path leftCrack = new Path();
        leftCrack.moveTo(6f, height * 0.55f);
        leftCrack.lineTo(27f, height * 0.61f);
        leftCrack.lineTo(35f, height * 0.53f);
        leftCrack.lineTo(42f, height * 0.57f);
        leftCrack.lineTo(51f, height * 0.47f);
        leftCrack.moveTo(27f, height * 0.61f);
        leftCrack.lineTo(24f, height * 0.72f);
        leftCrack.moveTo(35f, height * 0.53f);
        leftCrack.lineTo(33f, height * 0.43f);
        paint.setStrokeWidth(1.2f);
        paint.setColor(0xAAFFFFFF);
        canvas.drawPath(leftCrack, paint);
        paint.setStrokeWidth(0.65f);
        paint.setColor(0x5674BCE5);
        canvas.save();
        canvas.translate(1f, 1f);
        canvas.drawPath(leftCrack, paint);
        canvas.restore();

        Path rightCrack = new Path();
        rightCrack.moveTo(width - 7f, height * 0.16f);
        rightCrack.lineTo(width - 22f, height * 0.27f);
        rightCrack.lineTo(width - 29f, height * 0.39f);
        rightCrack.lineTo(width - 48f, height * 0.45f);
        rightCrack.moveTo(width - 22f, height * 0.27f);
        rightCrack.lineTo(width - 18f, height * 0.39f);
        rightCrack.moveTo(width - 29f, height * 0.39f);
        rightCrack.lineTo(width - 38f, height * 0.56f);
        rightCrack.moveTo(width - 48f, height * 0.45f);
        rightCrack.lineTo(width - 60f, height * 0.37f);
        paint.setStrokeWidth(1f);
        paint.setColor(0x99FFFFFF);
        canvas.drawPath(rightCrack, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawSnow(Canvas canvas, float width, float height) {
        float[] points = {
                width * 0.21f, height * 0.25f, 1.1f,
                width * 0.28f, height * 0.72f, 1.3f,
                width * 0.39f, height * 0.25f, 0.9f,
                width * 0.52f, height * 0.71f, 1.2f,
                width * 0.61f, height * 0.22f, 1.0f,
                width * 0.77f, height * 0.68f, 1.4f,
                width * 0.86f, height * 0.31f, 1.1f
        };
        for (int i = 0; i < points.length; i += 3) {
            float twinkle = 0.5f + 0.5f * (float) Math.sin(phase * 1.5f + i);
            paint.setColor(twinkle > 0.65f ? 0xEFFFFFFF : 0xA9FFFFFF);
            canvas.drawCircle(points[i], points[i + 1], points[i + 2], paint);
            paint.setColor(0x5577B7D9);
            canvas.drawCircle(points[i], points[i + 1], points[i + 2] + 1.8f, paint);
        }
    }

    private void drawPixelCharacter(Canvas canvas, String[] sprite, float x, float y,
                                    float cell, int palette) {
        float shadowWidth = sprite[0].length() * cell;
        paint.setColor(0x38709FBD);
        canvas.drawOval(x + 1f, y + sprite.length * cell - 1f,
                x + shadowWidth - 1f, y + sprite.length * cell + 3f, paint);

        for (int row = 0; row < sprite.length; row++) {
            String pixels = sprite[row];
            for (int col = 0; col < pixels.length(); col++) {
                char pixel = pixels.charAt(col);
                if (pixel == '.') continue;
                int color;
                if (pixel == '#') {
                    color = 0xFF32475C;
                } else if (pixel == 'O') {
                    color = palette == 0 ? 0xFFCF7543 : 0xFF75B9E6;
                } else if (pixel == 'W') {
                    color = 0xFFFFF8E8;
                } else if (pixel == 'B') {
                    color = 0xFF6689A4;
                } else if (pixel == 'C') {
                    color = 0xFF8FD4F5;
                } else {
                    color = 0xFF45667F;
                }
                pixelPaint.setColor(color);
                canvas.drawRect(x + col * cell, y + row * cell,
                        x + (col + 1) * cell + 0.2f, y + (row + 1) * cell + 0.2f, pixelPaint);
            }
        }

        paint.setColor(0xFF263D52);
        canvas.drawCircle(x + cell * 5.2f, y + cell * 4.1f, 0.75f, paint);
        if (palette == 0) {
            paint.setColor(0xFFFFD16C);
            canvas.drawRect(x + cell * 1f, y + cell * 1f,
                    x + cell * 3f, y + cell * 2f, paint);
        }
    }

    private void drawMessage(Canvas canvas, float width, float height) {
        paint.setColor(0x493F7898);
        paint.setTextSize(13f);
        paint.setFakeBoldText(true);
        paint.setLetterSpacing(0.025f);
        paint.setShadowLayer(2.2f, 0f, 1f, 0x887AAAC5);
        canvas.drawText("Buz ekibi", 136f, height * 0.34f, paint);
        paint.clearShadowLayer();
        paint.setFakeBoldText(false);
        paint.setLetterSpacing(0f);
        paint.setColor(0x6677A9C6);
        paint.setTextSize(9f);
        canvas.drawText("Durunca canlanir", 136f, height * 0.49f, paint);
    }
}
