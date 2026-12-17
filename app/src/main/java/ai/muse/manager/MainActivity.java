package ai.muse.manager;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.*;
import android.widget.*;

public class MainActivity extends Activity {
    static final String PREFS = "profiles";
    private final Class<?>[] activities = {Profile1Activity.class, Profile2Activity.class, Profile3Activity.class, Profile4Activity.class, Profile5Activity.class};
    private LinearLayout list;
    private TextView vpnStatus;
    private int dp(float n) { return (int)(n * getResources().getDisplayMetrics().density + .5f); }
    private GradientDrawable bg(int color, int radius) { GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d; }
    private TextView text(String value, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(null, Typeface.BOLD); return t; }
    private LinearLayout col() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private void pad(View v, int n) { v.setPadding(dp(n),dp(n),dp(n),dp(n)); }
    @Override public void onCreate(Bundle b) { super.onCreate(b); render(); }
    @Override protected void onResume() { super.onResume(); if (list != null) profiles(); updateVpn(); }
    private void render() {
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(0xfff2f2f7); scroll.setClipToPadding(false);
        scroll.setOnApplyWindowInsetsListener((v, insets) -> { v.setPadding(0, insets.getSystemWindowInsetTop(), 0, insets.getSystemWindowInsetBottom()); return insets.consumeSystemWindowInsets(); });
        LinearLayout root = col(); root.setPadding(dp(20),dp(18),dp(20),dp(32)); scroll.addView(root); setContentView(scroll);
        TextView eyebrow = text("MUSE REVIVE", 12, 0xff8e8e93, true); eyebrow.setLetterSpacing(.08f); root.addView(eyebrow);
        TextView title = text("Akun Saya", 34, 0xff1c1c1e, true); title.setPadding(0,dp(6),0,0); root.addView(title);
        TextView subtitle = text("Kelola semua akun muse.ai di satu tempat.", 15, 0xff8e8e93, false); subtitle.setPadding(0,dp(4),0,dp(22)); root.addView(subtitle);

        LinearLayout summary = new LinearLayout(this); summary.setGravity(Gravity.CENTER_VERTICAL); pad(summary,16); summary.setBackground(bg(Color.WHITE,16)); root.addView(summary);
        TextView mark = text("M", 20, Color.WHITE, true); mark.setGravity(Gravity.CENTER); mark.setBackground(bg(0xff5856d6,13)); summary.addView(mark,new LinearLayout.LayoutParams(dp(48),dp(48)));
        LinearLayout intro = col(); intro.setPadding(dp(14),0,0,0); summary.addView(intro,new LinearLayout.LayoutParams(0,-2,1));
        intro.addView(text("Ruang kerja Anda", 16, 0xff1c1c1e, true)); TextView introSub=text("Sesi terpisah untuk setiap profil",13,0xff8e8e93,false); introSub.setPadding(0,dp(4),0,0); intro.addView(introSub);
        vpnStatus = text("Memeriksa VPN…",12,0xff8e8e93,false); vpnStatus.setPadding(0,dp(6),0,0); intro.addView(vpnStatus);

        LinearLayout heading = new LinearLayout(this); heading.setGravity(Gravity.CENTER_VERTICAL); heading.setPadding(dp(4),dp(30),dp(4),dp(10)); root.addView(heading);
        heading.addView(text("PROFIL AKUN",12,0xff8e8e93,true),new LinearLayout.LayoutParams(0,-2,1)); TextView add=text("+ Tambah",14,0xff007aff,true); add.setPadding(dp(10),dp(10),0,dp(10)); heading.addView(add); add.setOnClickListener(v -> addProfile());
        list = col(); root.addView(list); profiles();
        TextView settings = text("PENGATURAN PERANGKAT", 12, 0xff8e8e93, true); settings.setPadding(dp(4),dp(30),0,dp(10)); root.addView(settings);
        addSetting(root, "VPN eksternal", "Kelola VPN perangkat", Settings.ACTION_VPN_SETTINGS, "V", 0xff007aff);
        addSetting(root, "Lokasi tiruan", "Pilih aplikasi di opsi developer", Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS, "◎", 0xff34c759);
        addSetting(root, "Zona waktu", "Atur tanggal dan waktu perangkat", Settings.ACTION_DATE_SETTINGS, "◷", 0xffff9500);
        TextView foot = text("MUSE Revive adalah aplikasi independen, bukan aplikasi resmi muse.ai.", 12, 0xff8e8e93, false); foot.setPadding(dp(4),dp(16),dp(4),0); root.addView(foot);
    }
    private void profiles() {
        list.removeAllViews(); android.content.SharedPreferences p = getSharedPreferences(PREFS, MODE_PRIVATE);
        int shown=0; for (int i=0;i<5;i++) { if (!p.getBoolean("active"+i,true)) continue; final int n=i; String name=p.getString("name"+i,"Akun " + (i+1)); String proxy=p.getString("proxy"+i,"");
            LinearLayout card=new LinearLayout(this); card.setGravity(Gravity.CENTER_VERTICAL); card.setPadding(dp(14),dp(14),dp(12),dp(14)); card.setBackground(bg(Color.WHITE,16));
            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2); if(shown++>0) cp.topMargin=dp(8); list.addView(card,cp);
            TextView icon=text(String.format(java.util.Locale.ROOT,"%02d",i+1),15,0xff5856d6,true); icon.setGravity(Gravity.CENTER); icon.setBackground(bg(0xffefefff,13)); card.addView(icon,new LinearLayout.LayoutParams(dp(46),dp(46)));
            LinearLayout info=col(); info.setPadding(dp(13),0,dp(4),0); card.addView(info,new LinearLayout.LayoutParams(0,-2,1)); TextView nameView=text(name,16,0xff1c1c1e,true); nameView.setSingleLine(true); nameView.setEllipsize(android.text.TextUtils.TruncateAt.END); info.addView(nameView);
            TextView sub=text(proxy.isEmpty()?"Koneksi perangkat":"Proxy: " + proxy,12,0xff8e8e93,false); sub.setSingleLine(true); sub.setEllipsize(android.text.TextUtils.TruncateAt.END); sub.setPadding(0,dp(4),0,0); info.addView(sub);
            TextView edit=text("Atur",14,0xff007aff,true); edit.setGravity(Gravity.CENTER); edit.setContentDescription("Atur " + name); card.addView(edit,new LinearLayout.LayoutParams(dp(52),dp(48))); edit.setOnClickListener(v -> editProfile(n));
            TextView arrow=text("›",26,0xffc7c7cc,false); arrow.setGravity(Gravity.CENTER); card.addView(arrow,new LinearLayout.LayoutParams(dp(20),dp(48)));
            card.setContentDescription("Buka profil " + name); card.setOnClickListener(v -> startActivity(new Intent(this, activities[n]).putExtra("name", name).putExtra("proxy", proxy)));
        }
        if (shown==0) { TextView empty=text("Belum ada profil. Ketuk + Tambah untuk memulai.",14,0xff8e8e93,false); pad(empty,16); empty.setBackground(bg(Color.WHITE,16)); list.addView(empty); }
    }
    private void editProfile(int n) {
        android.content.SharedPreferences p=getSharedPreferences(PREFS,MODE_PRIVATE); LinearLayout box=col(); box.setPadding(dp(24),dp(8),dp(24),0);
        EditText name=new EditText(this); name.setSingleLine(); name.setHint("Nama profil"); name.setText(p.getString("name"+n,"Akun "+(n+1))); box.addView(name);
        EditText proxy=new EditText(this); proxy.setSingleLine(); proxy.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI); proxy.setHint("Proxy HTTP: host:port (opsional)"); proxy.setText(p.getString("proxy"+n,"")); box.addView(proxy);
        TextView note=text("Gunakan proxy HTTP tanpa autentikasi. Kosongkan untuk koneksi langsung. Perubahan berlaku saat profil dibuka kembali.",12,0xff77778a,false); note.setPadding(0,dp(10),0,0); box.addView(note);
        TextView test=text("Uji proxy",14,0xff007aff,true); test.setPadding(0,dp(18),0,dp(10)); box.addView(test);
        TextView result=text("",12,0xff8e8e93,false); box.addView(result);
        test.setOnClickListener(v -> testProxy(proxy.getText().toString().trim(), test, result));
        TextView remove=text("Hapus profil dan sesi",14,0xffff3b30,true); remove.setPadding(0,dp(20),0,dp(8)); box.addView(remove);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Atur profil " + (n+1)).setView(box).setNegativeButton("Batal",null).setPositiveButton("Simpan",null).create();
        remove.setOnClickListener(v -> new AlertDialog.Builder(this).setTitle("Hapus profil?").setMessage("Nama, proxy, cookies, dan penyimpanan situs profil ini akan dibersihkan. Anda mungkin perlu login kembali. Tindakan ini tidak dapat dibatalkan.").setNegativeButton("Batal",null).setPositiveButton("Hapus",(d,w) -> { dialog.dismiss(); startActivityForResult(new Intent(this,activities[n]).putExtra("reset",true), 200+n); }).show());
        dialog.setOnShowListener(x -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> { String val=proxy.getText().toString().trim(); if (!val.isEmpty() && !validProxy(val)) { proxy.setError("Gunakan host:port yang valid, tanpa skema atau kredensial"); return; } String label=name.getText().toString().trim(); p.edit().putString("name"+n,label.isEmpty()?"Akun "+(n+1):label).putString("proxy"+n,val).apply(); profiles(); dialog.dismiss(); })); dialog.show();
    }
    private void addProfile() {
        android.content.SharedPreferences p=getSharedPreferences(PREFS,MODE_PRIVATE);
        for (int i=0;i<5;i++) if (!p.getBoolean("active"+i,true)) { p.edit().putBoolean("active"+i,true).apply(); profiles(); editProfile(i); return; }
        new AlertDialog.Builder(this).setTitle("Profil penuh").setMessage("Maksimal 5 profil. Hapus profil yang tidak digunakan untuk menambah profil baru.").setPositiveButton("OK",null).show();
    }
    @Override protected void onActivityResult(int request,int result,Intent data) {
        super.onActivityResult(request,result,data);
        if (request>=200 && request<205 && result==RESULT_OK) { int n=request-200; getSharedPreferences(PREFS,MODE_PRIVATE).edit().remove("name"+n).remove("proxy"+n).putBoolean("active"+n,false).apply(); profiles(); Toast.makeText(this,"Profil dan data situs dibersihkan",Toast.LENGTH_LONG).show(); }
    }
    private void updateVpn() {
        if (vpnStatus==null) return;
        android.net.ConnectivityManager cm=(android.net.ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);
        android.net.Network network=cm == null ? null : cm.getActiveNetwork();
        android.net.NetworkCapabilities caps=network == null ? null : cm.getNetworkCapabilities(network);
        boolean vpn=caps != null && caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_VPN);
        vpnStatus.setText(vpn ? "●  VPN aktif di jaringan utama" : "○  VPN tidak terdeteksi di jaringan utama");
        vpnStatus.setTextColor(vpn ? 0xff248a3d : 0xff8e8e93);
    }
    private void testProxy(String proxy, TextView button, TextView result) {
        if (!validProxy(proxy)) { result.setText("Masukkan proxy HTTP host:port yang valid."); return; }
        button.setEnabled(false); result.setText("Menguji koneksi ke muse.ai…");
        new Thread(() -> {
            String message;
            try (java.net.Socket socket=new java.net.Socket()) {
                int split=proxy.lastIndexOf(':'); socket.connect(new java.net.InetSocketAddress(proxy.substring(0,split),Integer.parseInt(proxy.substring(split+1))),5000); socket.setSoTimeout(5000);
                java.io.OutputStream out=socket.getOutputStream(); out.write("CONNECT muse.ai:443 HTTP/1.1\r\nHost: muse.ai:443\r\nConnection: close\r\n\r\n".getBytes(java.nio.charset.StandardCharsets.US_ASCII)); out.flush();
                java.io.BufferedReader in=new java.io.BufferedReader(new java.io.InputStreamReader(socket.getInputStream(),java.nio.charset.StandardCharsets.US_ASCII)); String line=in.readLine();
                message=(line != null && line.matches("HTTP/1\\.[01] 200(?: .*)?")) ? "Proxy menerima CONNECT. Login dan koneksi WebView belum diuji." : "Proxy menolak CONNECT atau meminta autentikasi.";
            } catch (Exception e) { message="Tidak dapat terhubung. Periksa alamat, port, dan jaringan."; }
            final String response=message; runOnUiThread(() -> { button.setEnabled(true); result.setText(response); });
        }).start();
    }
    static boolean validProxy(String value) { if (!value.matches("[A-Za-z0-9.-]+:[0-9]{1,5}")) return false; try { int port=Integer.parseInt(value.substring(value.lastIndexOf(':')+1)); return port>0 && port<=65535; } catch (NumberFormatException e) { return false; } }
    private void addSetting(LinearLayout root,String title,String desc,String action,String symbol,int color) {
        LinearLayout card=new LinearLayout(this); card.setGravity(Gravity.CENTER_VERTICAL); card.setPadding(dp(14),dp(12),dp(14),dp(12)); card.setBackground(bg(Color.WHITE,16));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.bottomMargin=dp(8); root.addView(card,p);
        TextView icon=text(symbol,18,Color.WHITE,true); icon.setGravity(Gravity.CENTER); icon.setBackground(bg(color,10)); card.addView(icon,new LinearLayout.LayoutParams(dp(38),dp(38)));
        LinearLayout info=col(); info.setPadding(dp(13),0,0,0); card.addView(info,new LinearLayout.LayoutParams(0,-2,1)); info.addView(text(title,15,0xff1c1c1e,true)); TextView detail=text(desc,12,0xff8e8e93,false); detail.setPadding(0,dp(4),0,0); info.addView(detail);
        TextView arrow=text("›",26,0xffc7c7cc,false); card.addView(arrow); card.setContentDescription(title + ", " + desc);
        card.setOnClickListener(v -> { try { startActivity(new Intent(action)); } catch (ActivityNotFoundException e) { Toast.makeText(this,"Pengaturan tidak tersedia di perangkat ini",Toast.LENGTH_LONG).show(); } });
    }
}
