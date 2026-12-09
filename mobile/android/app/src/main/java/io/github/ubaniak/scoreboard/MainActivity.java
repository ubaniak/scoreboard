package io.github.ubaniak.scoreboard;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.WindowManager;
import androidx.activity.EdgeToEdge;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        // Judges and the scoreboard display stay on screen for a whole bout.
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        enterFullscreen();

        openConnectLink(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        openConnectLink(intent);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            enterFullscreen();
        }
    }

    private void enterFullscreen() {
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.hide(WindowInsetsCompat.Type.systemBars());
        controller.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
    }

    /**
     * Handles scoreboard://connect?server=http://192.168.1.20:8080, which the desktop app's
     * "Connect a phone" QR code opens. Hands the address to the bundled connect page.
     */
    private void openConnectLink(Intent intent) {
        if (intent == null || bridge == null) {
            return;
        }
        Uri data = intent.getData();
        if (data == null || !"scoreboard".equals(data.getScheme()) || !"connect".equals(data.getHost())) {
            return;
        }
        String server = data.getQueryParameter("server");
        if (server == null) {
            return;
        }
        Uri serverUri = Uri.parse(server);
        String scheme = serverUri.getScheme();
        if (serverUri.getHost() == null || !("http".equals(scheme) || "https".equals(scheme))) {
            return;
        }
        String connectPage = bridge.getLocalUrl() + "/index.html?server=" + Uri.encode(server);
        bridge.getWebView().post(() -> bridge.getWebView().loadUrl(connectPage));
    }
}
