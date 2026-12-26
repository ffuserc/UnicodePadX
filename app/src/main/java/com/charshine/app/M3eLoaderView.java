package com.charshine.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;

/** Expressive Indeterminate 七形状轮转 + 波浪进度 */
public class M3eLoaderView extends View {
    private static final int N = 60;
    private static final float STEP_MS = 650f;
    private static final float SPRING_SETTLE = 297f;
    // 每个形状 60 个点，扁平存放 x0,y0,x1,y1,...
    private static final float[][] SHAPES = {
        {
            0.4540f, 0.0242f, 0.5077f, 0.0000f, 0.5538f, 0.0390f, 0.5871f, 0.0921f, 0.6346f, 0.1281f, 0.6943f, 0.1105f,
            0.7529f, 0.0873f, 0.8088f, 0.1048f, 0.8188f, 0.1648f, 0.8141f, 0.2273f, 0.8365f, 0.2818f, 0.8965f, 0.2998f,
            0.9577f, 0.3161f, 0.9864f, 0.3664f, 0.9544f, 0.4194f, 0.9136f, 0.4670f, 0.9057f, 0.5251f, 0.9454f, 0.5738f,
            0.9837f, 0.6240f, 0.9692f, 0.6797f, 0.9099f, 0.7006f, 0.8489f, 0.7157f, 0.8135f, 0.7625f, 0.8178f, 0.8252f,
            0.8160f, 0.8876f, 0.7670f, 0.9185f, 0.7070f, 0.8983f, 0.6483f, 0.8761f, 0.5945f, 0.9000f, 0.5611f, 0.9530f,
            0.5205f, 1.0000f, 0.4632f, 0.9906f, 0.4279f, 0.9381f, 0.3921f, 0.8869f, 0.3332f, 0.8815f, 0.2751f, 0.9049f,
            0.2143f, 0.9158f, 0.1779f, 0.8706f, 0.1819f, 0.8077f, 0.1811f, 0.7455f, 0.1323f, 0.7112f, 0.0714f, 0.6965f,
            0.0186f, 0.6663f, 0.0236f, 0.6082f, 0.0644f, 0.5605f, 0.0977f, 0.5086f, 0.0733f, 0.4536f, 0.0326f, 0.4061f,
            0.0136f, 0.3496f, 0.0581f, 0.3105f, 0.1189f, 0.2957f, 0.1744f, 0.2699f, 0.1829f, 0.2097f, 0.1783f, 0.1473f,
            0.2022f, 0.0936f, 0.2623f, 0.0937f, 0.3204f, 0.1171f, 0.3805f, 0.1238f, 0.4206f, 0.0772f, 0.4540f, 0.0242f,
        },
        {
            0.4366f, 0.0177f, 0.4883f, 0.0055f, 0.5410f, 0.0106f, 0.5902f, 0.0329f, 0.6341f, 0.0646f, 0.6845f, 0.0826f,
            0.7386f, 0.0864f, 0.7905f, 0.1013f, 0.8338f, 0.1317f, 0.8653f, 0.1745f, 0.8817f, 0.2269f, 0.8997f, 0.2769f,
            0.9333f, 0.3187f, 0.9710f, 0.3579f, 0.9939f, 0.4060f, 1.0000f, 0.4585f, 0.9885f, 0.5111f, 0.9645f, 0.5598f,
            0.9536f, 0.6122f, 0.9586f, 0.6660f, 0.9548f, 0.7199f, 0.9340f, 0.7686f, 0.8985f, 0.8081f, 0.8522f, 0.8341f,
            0.8035f, 0.8597f, 0.7667f, 0.8986f, 0.7354f, 0.9432f, 0.6930f, 0.9756f, 0.6429f, 0.9924f, 0.5892f, 0.9922f,
            0.5369f, 0.9772f, 0.4835f, 0.9736f, 0.4308f, 0.9870f, 0.3775f, 0.9945f, 0.3254f, 0.9845f, 0.2793f, 0.9583f,
            0.2439f, 0.9184f, 0.2117f, 0.8742f, 0.1681f, 0.8431f, 0.1184f, 0.8209f, 0.0775f, 0.7862f, 0.0504f, 0.7408f,
            0.0393f, 0.6886f, 0.0443f, 0.6344f, 0.0406f, 0.5810f, 0.0191f, 0.5301f, 0.0011f, 0.4804f, 0.0000f, 0.4274f,
            0.0161f, 0.3769f, 0.0485f, 0.3334f, 0.0867f, 0.2954f, 0.1115f, 0.2479f, 0.1245f, 0.1952f, 0.1501f, 0.1480f,
            0.1890f, 0.1121f, 0.2377f, 0.0905f, 0.2919f, 0.0851f, 0.3444f, 0.0740f, 0.3905f, 0.0465f, 0.3905f, 0.0465f,
        },
        {
            0.4347f, 0.0261f, 0.4854f, 0.0152f, 0.5369f, 0.0182f, 0.5863f, 0.0352f, 0.6307f, 0.0644f, 0.6731f, 0.0953f,
            0.7156f, 0.1262f, 0.7581f, 0.1570f, 0.8006f, 0.1879f, 0.8431f, 0.2188f, 0.8856f, 0.2496f, 0.9282f, 0.2808f,
            0.9647f, 0.3190f, 0.9889f, 0.3647f, 1.0000f, 0.4152f, 0.9970f, 0.4675f, 0.9819f, 0.5183f, 0.9657f, 0.5683f,
            0.9494f, 0.6182f, 0.9332f, 0.6682f, 0.9170f, 0.7181f, 0.9007f, 0.7681f, 0.8845f, 0.8180f, 0.8676f, 0.8682f,
            0.8408f, 0.9134f, 0.8034f, 0.9491f, 0.7578f, 0.9735f, 0.7064f, 0.9848f, 0.6088f, 0.9848f, 0.5086f, 0.9820f,
            0.4237f, 0.9769f, 0.3526f, 0.9698f, 0.2942f, 0.9607f, 0.2471f, 0.9498f, 0.2099f, 0.9370f, 0.1812f, 0.9226f,
            0.1599f, 0.9067f, 0.1445f, 0.8893f, 0.1337f, 0.8705f, 0.1248f, 0.8463f, 0.1085f, 0.7964f, 0.0923f, 0.7464f,
            0.0761f, 0.6965f, 0.0599f, 0.6465f, 0.0436f, 0.5966f, 0.0274f, 0.5467f, 0.0112f, 0.4967f, 0.0000f, 0.4448f,
            0.0032f, 0.3929f, 0.0201f, 0.3442f, 0.0498f, 0.3013f, 0.0904f, 0.2671f, 0.1329f, 0.2363f, 0.1754f, 0.2054f,
            0.2179f, 0.1745f, 0.2604f, 0.1437f, 0.3029f, 0.1128f, 0.3453f, 0.0819f, 0.3878f, 0.0511f, 0.3878f, 0.0511f,
        },
        {
            0.4971f, 0.0058f, 0.5482f, 0.0001f, 0.5995f, 0.0005f, 0.6505f, 0.0070f, 0.7005f, 0.0196f, 0.7491f, 0.0384f,
            0.7955f, 0.0631f, 0.8393f, 0.0940f, 0.8797f, 0.1310f, 0.9150f, 0.1724f, 0.9442f, 0.2170f, 0.9673f, 0.2641f,
            0.9843f, 0.3131f, 0.9952f, 0.3635f, 1.0000f, 0.4147f, 0.9987f, 0.4660f, 0.9914f, 0.5169f, 0.9779f, 0.5667f,
            0.9583f, 0.6150f, 0.9327f, 0.6611f, 0.9009f, 0.7045f, 0.8639f, 0.7440f, 0.8268f, 0.7811f, 0.7897f, 0.8183f,
            0.7525f, 0.8554f, 0.7139f, 0.8928f, 0.6713f, 0.9259f, 0.6257f, 0.9529f, 0.5779f, 0.9738f, 0.5283f, 0.9886f,
            0.4776f, 0.9973f, 0.4263f, 0.9999f, 0.3751f, 0.9964f, 0.3245f, 0.9869f, 0.2751f, 0.9712f, 0.2275f, 0.9495f,
            0.1824f, 0.9216f, 0.1402f, 0.8877f, 0.1020f, 0.8482f, 0.0698f, 0.8051f, 0.0436f, 0.7592f, 0.0236f, 0.7110f,
            0.0096f, 0.6613f, 0.0018f, 0.6104f, 0.0000f, 0.5591f, 0.0043f, 0.5080f, 0.0147f, 0.4575f, 0.0312f, 0.4083f,
            0.0539f, 0.3611f, 0.0825f, 0.3163f, 0.1173f, 0.2745f, 0.1548f, 0.2369f, 0.1919f, 0.1997f, 0.2290f, 0.1626f,
            0.2662f, 0.1255f, 0.2662f, 0.1255f, 0.3071f, 0.0894f, 0.3513f, 0.0593f, 0.3981f, 0.0354f, 0.4469f, 0.0175f,
        },
        {
            0.4828f, 0.0000f, 0.5327f, 0.0067f, 0.5773f, 0.0418f, 0.6181f, 0.0774f, 0.6615f, 0.1091f, 0.7148f, 0.1164f,
            0.7688f, 0.1201f, 0.7688f, 0.1201f, 0.8242f, 0.1272f, 0.8638f, 0.1597f, 0.8759f, 0.2057f, 0.8801f, 0.2657f,
            0.8843f, 0.3210f, 0.9081f, 0.3657f, 0.9446f, 0.4075f, 0.9837f, 0.4535f, 0.9992f, 0.4979f, 0.9855f, 0.5433f,
            0.9470f, 0.5891f, 0.9114f, 0.6299f, 0.8848f, 0.6757f, 0.8804f, 0.7300f, 0.8763f, 0.7893f, 0.8656f, 0.8365f,
            0.8266f, 0.8713f, 0.7743f, 0.8789f, 0.7185f, 0.8827f, 0.6649f, 0.8890f, 0.6208f, 0.9196f, 0.5801f, 0.9551f,
            0.5351f, 0.9914f, 0.4864f, 1.0000f, 0.4444f, 0.9795f, 0.3984f, 0.9398f, 0.3557f, 0.9027f, 0.3107f, 0.8850f,
            0.2542f, 0.8811f, 0.1935f, 0.8766f, 0.1500f, 0.8598f, 0.1236f, 0.8189f, 0.1178f, 0.7606f, 0.1141f, 0.7067f,
            0.1033f, 0.6542f, 0.0693f, 0.6123f, 0.0316f, 0.5691f, 0.0021f, 0.5279f, 0.0008f, 0.4749f, 0.0284f, 0.4340f,
            0.0668f, 0.3898f, 0.1015f, 0.3484f, 0.1138f, 0.2964f, 0.1175f, 0.2424f, 0.1229f, 0.1833f, 0.1472f, 0.1420f,
            0.1900f, 0.1232f, 0.2506f, 0.1185f, 0.3066f, 0.1147f, 0.3532f, 0.0987f, 0.3956f, 0.0620f, 0.4414f, 0.0223f,
        },
        {
            0.5220f, 0.0572f, 0.5820f, 0.0449f, 0.6390f, 0.0213f, 0.6390f, 0.0213f, 0.7030f, 0.0023f, 0.7653f, 0.0001f,
            0.8241f, 0.0126f, 0.8775f, 0.0380f, 0.9236f, 0.0746f, 0.9606f, 0.1203f, 0.9867f, 0.1734f, 0.9998f, 0.2319f,
            0.9983f, 0.2941f, 0.9802f, 0.3581f, 0.9562f, 0.4153f, 0.9432f, 0.4753f, 0.9447f, 0.5362f, 0.9606f, 0.5956f,
            0.9853f, 0.6541f, 0.9999f, 0.7179f, 0.9983f, 0.7795f, 0.9824f, 0.8371f, 0.9540f, 0.8888f, 0.9150f, 0.9329f,
            0.8672f, 0.9673f, 0.8126f, 0.9903f, 0.7530f, 1.0000f, 0.6902f, 0.9945f, 0.6276f, 0.9730f, 0.5701f, 0.9507f,
            0.5097f, 0.9413f, 0.4488f, 0.9464f, 0.3903f, 0.9657f, 0.3300f, 0.9896f, 0.2666f, 1.0000f, 0.2059f, 0.9946f,
            0.1495f, 0.9754f, 0.0995f, 0.9442f, 0.0577f, 0.9028f, 0.0260f, 0.8532f, 0.0062f, 0.7972f, 0.0001f, 0.7365f,
            0.0097f, 0.6732f, 0.0333f, 0.6126f, 0.0532f, 0.5542f, 0.0590f, 0.4934f, 0.0503f, 0.4329f, 0.0283f, 0.3753f,
            0.0064f, 0.3131f, 0.0001f, 0.2502f, 0.0091f, 0.1903f, 0.0315f, 0.1354f, 0.0654f, 0.0873f, 0.1090f, 0.0478f,
            0.1605f, 0.0189f, 0.2178f, 0.0023f, 0.2793f, 0.0000f, 0.3430f, 0.0138f, 0.4018f, 0.0385f, 0.4610f, 0.0551f,
        },
        {
            0.6120f, 0.0100f, 0.6621f, 0.0023f, 0.7106f, 0.0000f, 0.7570f, 0.0032f, 0.8008f, 0.0119f, 0.8417f, 0.0263f,
            0.8792f, 0.0465f, 0.9128f, 0.0725f, 0.9417f, 0.1040f, 0.9648f, 0.1396f, 0.9821f, 0.1788f, 0.9936f, 0.2212f,
            0.9996f, 0.2664f, 1.0000f, 0.3139f, 0.9950f, 0.3632f, 0.9847f, 0.4139f, 0.9691f, 0.4656f, 0.9485f, 0.5179f,
            0.9227f, 0.5702f, 0.8921f, 0.6221f, 0.8566f, 0.6733f, 0.8163f, 0.7232f, 0.7714f, 0.7714f, 0.7714f, 0.7714f,
            0.7232f, 0.8163f, 0.6733f, 0.8566f, 0.6221f, 0.8921f, 0.5702f, 0.9227f, 0.5179f, 0.9485f, 0.4656f, 0.9691f,
            0.4139f, 0.9847f, 0.3632f, 0.9950f, 0.3139f, 1.0000f, 0.2664f, 0.9996f, 0.2212f, 0.9936f, 0.1788f, 0.9821f,
            0.1396f, 0.9648f, 0.1040f, 0.9417f, 0.0725f, 0.9128f, 0.0465f, 0.8792f, 0.0263f, 0.8417f, 0.0119f, 0.8008f,
            0.0032f, 0.7570f, 0.0000f, 0.7106f, 0.0023f, 0.6621f, 0.0100f, 0.6120f, 0.0229f, 0.5608f, 0.0410f, 0.5087f,
            0.0642f, 0.4564f, 0.0924f, 0.4042f, 0.1255f, 0.3526f, 0.1634f, 0.3020f, 0.2060f, 0.2529f, 0.2529f, 0.2060f,
            0.3020f, 0.1634f, 0.3526f, 0.1255f, 0.4042f, 0.0924f, 0.4564f, 0.0642f, 0.5087f, 0.0410f, 0.5608f, 0.0229f,
        },
    };

    private int primaryColor = 0xFF6750A4;
    private int trackColor = 0xFFE8DEF8;
    private final Paint paint = new Paint(1);
    private final Paint track = new Paint(1);
    private long t0 = System.currentTimeMillis();
    private long until = 0;
    private boolean indeterminate = true;
    private float progress = 0.42f;

    public void setColors(int primary, int track) {
        this.primaryColor = primary;
        this.trackColor = track;
        invalidate();
    }

    private static float dp(Context c, float v) {
        return v * c.getResources().getDisplayMetrics().density;
    }

    public M3eLoaderView(Context c) { super(c); paint.setAntiAlias(true); track.setAntiAlias(true);
        paint.setStyle(Paint.Style.FILL); track.setStyle(Paint.Style.STROKE);
        track.setStrokeWidth(dp(c, 4)); track.setStrokeCap(Paint.Cap.ROUND); }
    public void setProgress(float p) { this.progress = Math.max(0, Math.min(1, p)); this.indeterminate = false; until = 0; invalidate(); }
    public void setIndeterminate(boolean b) { this.indeterminate = b; invalidate(); }
    public void showFor(long ms) { until = System.currentTimeMillis() + ms; setVisibility(VISIBLE); invalidate(); }

    private static float spring(float ms) {
        float t = ms / 1000f;
        return (float) (1 - Math.exp(-6f * t) * Math.cos(9f * t));
    }

    private static int withAlpha(int color, float alpha) {
        int a = Math.round(((color >>> 24) & 0xFF) * alpha);
        return (color & 0x00FFFFFF) | (a << 24);
    }

    private static float waveY(float x, float x0, float wl, float amp, float phase, float cy) {
        return cy + amp * (float) Math.sin(2 * Math.PI * (x - x0) / wl - phase);
    }

    /** 画 [startX, endX] 的一段正弦波浪线（相位锚定在 x0） */
    private static void buildWave(Path p, float startX, float endX, float x0, float cy,
                                  float wl, float amp, float phase) {
        p.reset();
        if (endX <= startX) return;
        float step = Math.max(1.5f, wl / 20f);
        p.moveTo(startX, waveY(startX, x0, wl, amp, phase, cy));
        float x = startX;
        while (x < endX) {
            x = Math.min(endX, x + step);
            p.lineTo(x, waveY(x, x0, wl, amp, phase, cy));
        }
    }

    /** 形状后面的多层柔和光晕（primary 低透明度） */
    private void drawGlow(Canvas c, float cx, float cy, float size) {
        Paint g = new Paint(Paint.ANTI_ALIAS_FLAG);
        g.setStyle(Paint.Style.FILL);
        float[] radii = { size * 0.80f, size * 1.00f, size * 1.22f };
        float[] alphas = { 0.20f, 0.11f, 0.055f };
        for (int i = 0; i < radii.length; i++) {
            g.setShader(new RadialGradient(
                    cx, cy, radii[i],
                    new int[]{
                            withAlpha(primaryColor, alphas[i]),
                            withAlpha(primaryColor, alphas[i] * 0.4f),
                            withAlpha(primaryColor, 0f)
                    },
                    new float[]{0f, 0.5f, 1f},
                    Shader.TileMode.CLAMP));
            c.drawCircle(cx, cy, radii[i], g);
        }
        g.setShader(null);
    }

    @Override protected void onDraw(Canvas c) {
        long now = System.currentTimeMillis();
        if (until > 0 && now > until) { until = 0; setVisibility(GONE); return; }
        float W = getWidth(), H = getHeight();
        paint.setColor(primaryColor);
        track.setColor(trackColor);
        float t = now - t0;

        // 顶部：七形状轮转，每 650ms 一步、转 90°、弹簧过冲后停顿（点与点之间连续插值）
        float stepIdx = (float) Math.floor(t / STEP_MS);
        int from = ((int) stepIdx) % SHAPES.length;
        int to = (from + 1) % SHAPES.length;
        float local = t % STEP_MS;
        float e = local >= SPRING_SETTLE ? 1f : spring(local);
        float size = Math.min(W, H) * 0.68f;
        float shapeCy = H * 0.40f;

        // 多层柔和光晕
        drawGlow(c, W / 2f, shapeCy, size);

        c.save();
        c.translate(W / 2f, shapeCy);
        c.rotate((stepIdx * 90f + 90f * e) % 360f);
        Path p = new Path();
        float[] a = SHAPES[from], b = SHAPES[to];
        for (int i = 0; i < N; i++) {
            float x = (a[i*2] + (b[i*2] - a[i*2]) * e - 0.5f) * size;
            float y = (a[i*2+1] + (b[i*2+1] - a[i*2+1]) * e - 0.5f) * size;
            if (i == 0) p.moveTo(x, y); else p.lineTo(x, y);
        }
        p.close();
        c.drawPath(p, paint);
        c.restore();

        // 底部：波浪进度（浅色波浪轨道 + primary 实色 active 波浪）
        float waveW = Math.min(W - dp(getContext(), 16), dp(getContext(), 160));
        float waveLeft = (W - waveW) / 2f;
        float waveRight = waveLeft + waveW;
        float cy = H * 0.86f;
        float wl = dp(getContext(), 40);
        float amp = dp(getContext(), 3);
        if (!indeterminate && (progress < 0.05f || progress > 0.95f)) amp = 0f;
        float phase = (t / 1000f) * (float) (2 * Math.PI);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(getContext(), 4));
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);

        Path w = new Path();

        // 1) 波浪轨道：primary 25% 透明度，铺满整条，与 active 同相位、同振幅
        paint.setColor(withAlpha(primaryColor, 0.25f));
        buildWave(w, waveLeft, waveRight, waveLeft, cy, wl, amp, phase);
        c.drawPath(w, paint);

        // 2) active 波浪：primary 实色
        paint.setColor(primaryColor);
        if (indeterminate) {
            // 不定进度：一段 active 波浪在轨道上循环移动
            float seg = waveW * 0.36f;
            float cycle = 1500f;
            float head = ((t % cycle) / cycle) * (waveW + seg);
            float sx = waveLeft - seg + head;
            float ex = sx + seg;
            float dsx = Math.max(sx, waveLeft);
            float dex = Math.min(ex, waveRight);
            if (dex > dsx) {
                buildWave(w, dsx, dex, waveLeft, cy, wl, amp, phase);
                c.drawPath(w, paint);
            }
        } else {
            // 确定进度：从左画到 progress
            float ex = waveLeft + waveW * progress;
            if (ex > waveLeft) {
                buildWave(w, waveLeft, ex, waveLeft, cy, wl, amp, phase);
                c.drawPath(w, paint);
            }
        }

        paint.setStyle(Paint.Style.FILL);
        invalidate();
    }
}
