package uz.asosiy.tv;

import android.content.pm.ActivityInfo;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebChromeClient;
import androidx.core.view.*;
import com.getcapacitor.BridgeActivity;
import com.getcapacitor.BridgeWebChromeClient;

public class MainActivity extends BridgeActivity {
    private View full;
    private WebChromeClient.CustomViewCallback callback;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        immersive();
        // tik holatda tepa qism oqarmasin
        getWindow().setBackgroundDrawable(new ColorDrawable(Color.BLACK));
        ((View) bridge.getWebView().getParent()).setBackgroundColor(Color.BLACK);
        // ilovaning to'liq ekran tugmasi APK ichida ham ishlashi uchun
        bridge.getWebView().setWebChromeClient(new BridgeWebChromeClient(bridge) {
            // video ochilguncha kulrang "play" rasmi chiqmasin
            @Override
            public Bitmap getDefaultVideoPoster() {
                return Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
            }

            @Override
            public void onShowCustomView(View v, CustomViewCallback c) {
                if (full != null) { c.onCustomViewHidden(); return; }
                full = v;
                callback = c;
                ((ViewGroup) getWindow().getDecorView()).addView(v, new ViewGroup.LayoutParams(-1, -1));
                immersive();
                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
            }

            @Override
            public void onHideCustomView() {
                if (full == null) return;
                ViewGroup root = (ViewGroup) getWindow().getDecorView();
                root.removeView(full);
                full = null;
                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
                callback.onCustomViewHidden();
                immersive();
            }
        });
    }

    // tizim satri va pastki tugmalar yashirin; chetdan surilsa vaqtincha chiqadi
    private void immersive() {
        WindowInsetsControllerCompat c = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        c.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        c.hide(WindowInsetsCompat.Type.systemBars());
    }

    @Override
    public void onResume() {
        super.onResume();
        immersive();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) immersive();
    }
}
