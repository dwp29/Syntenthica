package ai.muse.manager;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.*;
import android.view.*;
import android.widget.*;
import androidx.webkit.ProxyConfig;
import androidx.webkit.ProxyController;
import androidx.webkit.WebViewFeature;

public abstract class ProfileActivity extends Activity {
    private static boolean directoryConfigured;
    private WebView web;
    private ValueCallback<Uri[]> files;
    protected abstract int profile();
    @Override public void onCreate(Bundle state) {
        // Each activity runs in a dedicated process, giving every account a separate cookie/storage directory.
        if (!directoryConfigured) {
            WebView.setDataDirectorySuffix("profile_" + profile());
            directoryConfigured = true;
        }
        super.onCreate(state);
        if (getIntent().getBooleanExtra("reset", false)) { resetProfile(); return; }
        LinearLayout layout=new LinearLayout(this); layout.setOrientation(LinearLayout.VERTICAL); layout.setBackgroundColor(0xfff2f2f7); layout.setOnApplyWindowInsetsListener((v, insets) -> { v.setPadding(0, insets.getSystemWindowInsetTop(), 0, insets.getSystemWindowInsetBottom()); return insets.consumeSystemWindowInsets(); }); setContentView(layout);
        LinearLayout bar=new LinearLayout(this); bar.setGravity(Gravity.CENTER_VERTICAL); bar.setPadding(12,8,12,8); bar.setBackgroundColor(0xfff2f2f7); layout.addView(bar);
        TextView close=new TextView(this); close.setText("‹  Profil"); close.setTextColor(0xff007aff); close.setTextSize(17); close.setGravity(Gravity.CENTER); close.setPadding(12,12,20,12); bar.addView(close); close.setOnClickListener(v -> finish());
        TextView title=new TextView(this); title.setText(getIntent().getStringExtra("name") == null ? "Akun " + (profile()+1) : getIntent().getStringExtra("name")); title.setTextSize(17); title.setTextColor(0xff19192c); title.setPadding(16,0,0,0); bar.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        web=new WebView(this); layout.addView(web,new LinearLayout.LayoutParams(-1,0,1));
        web.getSettings().setJavaScriptEnabled(true); web.getSettings().setDomStorageEnabled(true); web.getSettings().setAllowFileAccess(false); web.getSettings().setAllowContentAccess(false); web.getSettings().setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        CookieManager.getInstance().setAcceptCookie(true);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri=request.getUrl(); String scheme=uri.getScheme();
                if ("https".equalsIgnoreCase(scheme)) return false;
                Toast.makeText(ProfileActivity.this,"Tautan non-HTTPS diblokir demi keamanan",Toast.LENGTH_SHORT).show(); return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (files != null) files.onReceiveValue(null); files=callback;
                try { startActivityForResult(params.createIntent(), 101); return true; } catch (ActivityNotFoundException e) { files=null; return false; }
            }
        });
        String proxy=getIntent().getStringExtra("proxy");
        if (proxy == null) proxy="";
        if (!proxy.isEmpty() && !MainActivity.validProxy(proxy)) { error("Konfigurasi proxy tidak valid. Periksa pengaturan profil."); return; }
        if (!WebViewFeature.isFeatureSupported(WebViewFeature.PROXY_OVERRIDE)) {
            if (!proxy.isEmpty()) { error("WebView pada perangkat ini tidak mendukung proxy. Perbarui Android System WebView atau hapus proxy profil."); return; }
            load(); return;
        }
        try {
            if (proxy.isEmpty()) ProxyController.getInstance().clearProxyOverride(getMainExecutor(), this::load);
            else ProxyController.getInstance().setProxyOverride(new ProxyConfig.Builder().addProxyRule("http://"+proxy).build(),getMainExecutor(),this::load);
        } catch (RuntimeException e) { error("Pengaturan jaringan gagal diterapkan. Profil tidak dibuka untuk mencegah kebocoran koneksi."); }
    }
    private void resetProfile() {
        WebView cleanup = new WebView(this);
        cleanup.clearHistory(); cleanup.clearCache(true); cleanup.clearFormData();
        WebStorage.getInstance().deleteAllData();
        WebViewDatabase.getInstance(this).clearHttpAuthUsernamePassword();
        GeolocationPermissions.getInstance().clearAll();
        CookieManager.getInstance().removeAllCookies(value -> {
            CookieManager.getInstance().flush(); cleanup.destroy(); setResult(RESULT_OK); finish();
        });
    }
    private void load() { if (!isFinishing() && !isDestroyed()) web.loadUrl("https://muse.ai/"); }
    private void error(String message) { new AlertDialog.Builder(this).setTitle("Profil tidak dapat dibuka").setMessage(message).setPositiveButton("Tutup",(d,w)->finish()).setCancelable(false).show(); }
    @Override protected void onActivityResult(int request, int result, Intent data) { super.onActivityResult(request,result,data); if (request==101 && files!=null) { files.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result,data)); files=null; } }
    @Override public void onBackPressed() { if (web != null && web.canGoBack()) web.goBack(); else super.onBackPressed(); }
    @Override protected void onDestroy() { if (files!=null) { files.onReceiveValue(null); files=null; } if (web!=null) { ((android.view.ViewGroup)web.getParent()).removeView(web); web.destroy(); web=null; } super.onDestroy(); }
}
