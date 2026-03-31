package com.example.aimusicapp.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebViewClient;
import android.webkit.WebView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.aimusicapp.R;

public class YouTubePlayerActivity extends AppCompatActivity {

    WebView webView;
    String videoId;
    private boolean openedExternal = false;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_youtube_player);

        webView = findViewById(R.id.webViewYoutube);
        videoId = getIntent().getStringExtra("VIDEO_ID");

        if (videoId == null || videoId.trim().isEmpty()) {
            Toast.makeText(this, "Invalid YouTube video", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setMediaPlaybackRequiresUserGesture(false);
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient());
        webView.addJavascriptInterface(new JsBridge(), "AndroidBridge");

        String html = "<!doctype html><html><head>"
                + "<meta name='viewport' content='width=device-width, initial-scale=1.0'/>"
                + "<style>html,body{margin:0;padding:0;background:#000;height:100%;overflow:hidden;}#player{width:100%;height:100%;}</style>"
                + "<script src='https://www.youtube.com/iframe_api'></script>"
                + "<script>"
                + "var player;"
                + "function onYouTubeIframeAPIReady(){"
                + "player=new YT.Player('player',{"
                + "videoId:'" + videoId + "',"
                + "playerVars:{autoplay:1,playsinline:1,rel:0,modestbranding:1},"
                + "events:{onError:onPlayerError}"
                + "});"
                + "}"
                + "function onPlayerError(event){"
                + "if(window.AndroidBridge){AndroidBridge.onPlayerError(String(event.data));}"
                + "}"
                + "</script></head><body><div id='player'></div></body></html>";

        webView.loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "utf-8", null);
    }

    private void openInYouTube() {
        if (openedExternal) {
            return;
        }
        openedExternal = true;
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=" + videoId));
        startActivity(intent);
    }

    private class JsBridge {
        @JavascriptInterface
        public void onPlayerError(String code) {
            runOnUiThread(() -> {
                if ("153".equals(code)) {
                    Toast.makeText(YouTubePlayerActivity.this, "Embedded playback blocked. Opening in YouTube.", Toast.LENGTH_SHORT).show();
                    openInYouTube();
                }
            });
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.removeJavascriptInterface("AndroidBridge");
            webView.destroy();
        }
        super.onDestroy();
    }
}
