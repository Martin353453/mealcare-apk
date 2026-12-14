package com.martin.mealcare;

import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.getcapacitor.BridgeActivity;
import java.util.Locale;

public class MainActivity extends BridgeActivity {
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private String pendingSpeech = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Window window = getWindow();
        WindowCompat.setDecorFitsSystemWindows(window, false);
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            window.setAttributes(lp);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.setNavigationBarContrastEnforced(false);
            window.setStatusBarContrastEnforced(false);
        }

        // 初始化安卓原生中文语音合成 (解决 Android WebView 不支持 speechSynthesis 的问题)
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int res = tts.setLanguage(Locale.SIMPLIFIED_CHINESE);
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    res = tts.setLanguage(Locale.CHINESE);
                }
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts.setLanguage(Locale.getDefault());
                }
                tts.setSpeechRate(0.95f);
                tts.setPitch(1.0f);
                ttsReady = true;
                if (pendingSpeech != null) {
                    speakNative(pendingSpeech);
                    pendingSpeech = null;
                }
            }
        });

        // 默认浅色模式：深色状态栏/导航栏图标
        applySystemBarAppearance(true);

        // 注入 JS 桥接：同步状态栏图标颜色 + 调用原生中文语音播报
        WebView webView = getBridge() != null ? getBridge().getWebView() : null;
        if (webView != null) {
            webView.addJavascriptInterface(new Object() {
                @JavascriptInterface
                public void setLightBars(final boolean isLight) {
                    runOnUiThread(() -> applySystemBarAppearance(isLight));
                }

                @JavascriptInterface
                public void speak(final String text) {
                    runOnUiThread(() -> speakNative(text));
                }

                @JavascriptInterface
                public void stopSpeak() {
                    runOnUiThread(() -> {
                        if (tts != null) {
                            tts.stop();
                        }
                    });
                }
            }, "AndroidBridge");
        }

        // 将系统真实状态栏和底部手势条高度写入 CSS 变量，防止刘海/挖孔遮挡内容
        View decorView = window.getDecorView();
        ViewCompat.setOnApplyWindowInsetsListener(decorView, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            float density = getResources().getDisplayMetrics().density;
            int topDp = Math.round(bars.top / density);
            int botDp = Math.round(bars.bottom / density);
            WebView wv = getBridge() != null ? getBridge().getWebView() : null;
            if (wv != null) {
                final String js = "document.documentElement.style.setProperty('--safe-top','" + Math.max(topDp, 16) + "px');"
                    + "document.documentElement.style.setProperty('--safe-bot','" + Math.max(botDp, 12) + "px');";
                wv.post(() -> wv.evaluateJavascript(js, null));
            }
            return insets;
        });
        ViewCompat.requestApplyInsets(decorView);
    }

    private void speakNative(String text) {
        if (text == null || text.trim().isEmpty()) return;
        if (!ttsReady || tts == null) {
            pendingSpeech = text;
            return;
        }
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "care_" + System.currentTimeMillis());
    }

    private void applySystemBarAppearance(boolean isLightBackground) {
        Window window = getWindow();
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(window, window.getDecorView());
        if (controller != null) {
            controller.setAppearanceLightStatusBars(isLightBackground);
            controller.setAppearanceLightNavigationBars(isLightBackground);
        }
    }

    @Override
    public void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
