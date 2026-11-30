package com.magicpaint.app;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import com.getcapacitor.BridgeActivity;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/* Menerima file .ipv / .drm dari aplikasi lain ("Buka dengan" / "Bagikan"), menyalinnya ke cache,
   lalu memberi tahu web app lewat window.mpOpenPath(path, nama). */
public class MainActivity extends BridgeActivity {
  @Override protected void onCreate(Bundle b) { super.onCreate(b); handle(getIntent()); }
  @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); handle(i); }

  private void handle(Intent intent) {
    if (intent == null) return;
    String a = intent.getAction();
    Uri uri = null;
    if (Intent.ACTION_VIEW.equals(a)) uri = intent.getData();
    else if (Intent.ACTION_SEND.equals(a)) uri = intent.getParcelableExtra(Intent.EXTRA_STREAM);
    if (uri == null) return;
    try {
      String name = "shared.ipv";
      Cursor c = getContentResolver().query(uri, null, null, null, null);
      if (c != null) {
        if (c.moveToFirst()) { int ix = c.getColumnIndex(OpenableColumns.DISPLAY_NAME); if (ix >= 0) name = c.getString(ix); }
        c.close();
      }
      String safe = name.replaceAll("[^A-Za-z0-9._-]", "_");
      File out = new File(getCacheDir(), "incoming_" + System.currentTimeMillis() + "_" + safe);
      InputStream in = getContentResolver().openInputStream(uri);
      OutputStream os = new FileOutputStream(out);
      byte[] buf = new byte[65536]; int n;
      while ((n = in.read(buf)) > 0) os.write(buf, 0, n);
      os.close(); in.close();
      final String js = "(function(){var p=['" + out.getAbsolutePath() + "','" + safe + "'];if(window.mpOpenPath)window.mpOpenPath(p[0],p[1]);else window.__mpPending=p;})()";
      new Handler(Looper.getMainLooper()).postDelayed(() -> {
        if (getBridge() != null && getBridge().getWebView() != null) getBridge().getWebView().evaluateJavascript(js, null);
      }, 1200);
    } catch (Exception e) { /* abaikan */ }
  }
}
