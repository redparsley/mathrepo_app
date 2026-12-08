package com.example.mathrepo.ui;

import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONObject;

import java.util.Locale;

/** Renders bundled math locally. A formula is data, never HTML or executable code. */
public final class FormulaView extends WebView {
    private static final String BASE = "file:///android_asset/katex/";

    @SuppressWarnings("deprecation")
    public FormulaView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setBackgroundColor(Color.TRANSPARENT);
        setVerticalScrollBarEnabled(false);
        setHorizontalScrollBarEnabled(false);
        setFocusable(false);
        getSettings().setJavaScriptEnabled(true);
        getSettings().setAllowFileAccess(false);
        getSettings().setAllowContentAccess(false);
        getSettings().setAllowFileAccessFromFileURLs(false);
        getSettings().setAllowUniversalAccessFromFileURLs(false);
        getSettings().setBlockNetworkLoads(true);
        setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return true;
            }
        });
    }

    public void showFormula(String latex, int color, boolean centered, int size) {
        String literal = JSONObject.quote(latex).replace("<", "\\u003c");
        String cssColor = String.format(Locale.ROOT, "#%06X", 0xFFFFFF & color);
        String align = centered ? "center" : "flex-start";
        String html = "<!doctype html><html lang='ru'><head><meta charset='utf-8'>"
                + "<meta name='viewport' content='width=device-width, initial-scale=1'>"
                + "<link rel='stylesheet' href='katex.min.css'>"
                + "<style>html,body{margin:0;width:100%;height:100%;background:transparent;overflow:hidden}"
                + "body{display:flex;align-items:center;justify-content:" + align
                + ";color:" + cssColor + ";font:" + size + "px sans-serif}"
                + "#formula{max-width:100%}.katex{font-size:1em}</style>"
                + "<script src='katex.min.js'></script></head><body><span id='formula'></span>"
                + "<script>const f=document.getElementById('formula'), t=" + literal + ";"
                + "try{katex.render(t,f,{throwOnError:true,strict:'ignore',trust:false,maxExpand:100});}"
                + "catch(e){f.textContent=t;}</script></body></html>";
        loadDataWithBaseURL(BASE, html, "text/html", "UTF-8", null);
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        // Keep taps on a formula available to the native answer card.
        return false;
    }
}
