package com.madhuranga.jddownloader;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.os.*;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.widget.*;
import java.net.URLDecoder;
import java.util.*;
import java.util.regex.*;

public class MainActivity extends Activity {
    private EditText links;
    private LinearLayout queue;
    private TextView storage;
    private final Map<Long, TextView> rows = new LinkedHashMap<>();
    private final Map<Long, Long> lastBytes = new HashMap<>();
    private final Map<Long, Long> lastTime = new HashMap<>();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private DownloadManager dm;
    private final Runnable refresher = new Runnable() {
        @Override public void run() { refreshDownloads(); handler.postDelayed(this, 1000); }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        dm = (DownloadManager)getSystemService(DOWNLOAD_SERVICE);
        buildUi();
        handleIncoming(getIntent());
        handler.post(refresher);
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(22), dp(18), dp(24));
        root.setBackgroundColor(0xff10141d);
        scroll.addView(root);
        setContentView(scroll);

        root.addView(text("JD Downloader", 27, 0xffffffff, true));
        root.addView(text("Fast • Reliable • Resumable downloads", 13, 0xffaab6ca, false));
        root.addView(space(12));

        Button openBrowser = button("OPEN IN-APP BROWSER • AD BLOCK");
        root.addView(openBrowser);
        openBrowser.setOnClickListener(v -> startActivity(new Intent(this, BrowserActivity.class)));

        root.addView(space(14));
        root.addView(text("LINK GRABBER", 12, 0xff8ea5c9, true));

        links = new EditText(this);
        links.setHint("Paste one or more HTTP/HTTPS links (one per line)");
        links.setHintTextColor(0xff8490a3);
        links.setTextColor(0xffffffff);
        links.setGravity(Gravity.TOP);
        links.setMinLines(4);
        links.setPadding(dp(14), dp(12), dp(14), dp(12));
        links.setBackgroundColor(0xff202938);
        root.addView(links, new LinearLayout.LayoutParams(-1, dp(120)));

        Button add = button("ADD LINKS TO QUEUE");
        root.addView(add);
        add.setOnClickListener(v -> addLinks());

        Button importTxt = button("IMPORT LINKS FROM .TXT");
        root.addView(importTxt);
        importTxt.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.setType("text/plain"); i.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(i, 44);
        });

        root.addView(space(18));
        root.addView(text("STORAGE", 12, 0xff8ea5c9, true));
        storage = text("", 13, 0xffd7e1f2, false);
        root.addView(storage);
        root.addView(space(18));
        root.addView(text("DOWNLOAD QUEUE", 12, 0xff8ea5c9, true));
        queue = new LinearLayout(this);
        queue.setOrientation(LinearLayout.VERTICAL);
        root.addView(queue);
        updateStorage();
        TextView creatorCredit = text("Created by Madhuranga Yasanath", 11, 0xff8494ab, false);
        creatorCredit.setGravity(Gravity.CENTER);
        creatorCredit.setPadding(0, dp(16), 0, dp(5));
        root.addView(creatorCredit, new LinearLayout.LayoutParams(-1, -2));
    }

    private void handleIncoming(Intent intent) {
        if (intent == null) return;
        if (Intent.ACTION_VIEW.equals(intent.getAction()) && intent.getData() != null) {
            Intent browser = new Intent(this, BrowserActivity.class);
            browser.putExtra("initial_url", intent.getDataString());
            startActivity(browser);
            return;
        }
        String value = null;
        if (Intent.ACTION_SEND.equals(intent.getAction()))
            value = intent.getStringExtra(Intent.EXTRA_TEXT);
        if (value != null) links.setText(value);
    }

    private void addLinks() {
        String raw = links.getText().toString();
        Matcher m = Pattern.compile("https?://[^\\s<>\\\"']+", Pattern.CASE_INSENSITIVE).matcher(raw);
        int count = 0;
        while (m.find()) {
            String url = m.group().replaceAll("[),;]+$", "");
            if (enqueue(url)) count++;
        }
        Toast.makeText(this, count + " link(s) added", Toast.LENGTH_SHORT).show();
        links.setText("");
    }

    private boolean enqueue(String url) {
        try {
            Uri uri = Uri.parse(url);
            if (!("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))) return false;
            String name = uri.getLastPathSegment();
            if (name == null || name.trim().isEmpty()) name = "download-" + System.currentTimeMillis();
            name = URLDecoder.decode(name, "UTF-8").replaceAll("[^a-zA-Z0-9._ -]", "_");
            DownloadManager.Request req = new DownloadManager.Request(uri);
            req.setTitle(name);
            req.setDescription("JD Downloader");
            req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            req.setAllowedOverMetered(true);
            req.setAllowedOverRoaming(false);
            req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "JD Downloader/" + name);
            long id = dm.enqueue(req);
            TextView row = text(name + "\nQueued", 14, 0xffffffff, true);
            row.setPadding(dp(12), dp(12), dp(12), dp(12));
            row.setBackgroundColor(0xff202938);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.bottomMargin = dp(8);
            queue.addView(row, lp);
            rows.put(id, row);
            lastBytes.put(id, 0L);
            lastTime.put(id, System.currentTimeMillis());
            AlphaAnimation fade = new AlphaAnimation(0.35f, 1f);
            fade.setDuration(450); row.startAnimation(fade);
            return true;
        } catch (Exception e) {
            Toast.makeText(this, "Could not add link: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return false;
        }
    }

    private void refreshDownloads() {
        if (rows.isEmpty()) return;
        for (Map.Entry<Long, TextView> entry : rows.entrySet()) {
            Cursor c = null;
            try {
                c = dm.query(new DownloadManager.Query().setFilterById(entry.getKey()));
                if (c != null && c.moveToFirst()) {
                    int status = c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
                    long done = c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
                    long total = c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
                    long now = System.currentTimeMillis();
                    long oldBytes = lastBytes.containsKey(entry.getKey()) ? lastBytes.get(entry.getKey()) : done;
                    long oldTime = lastTime.containsKey(entry.getKey()) ? lastTime.get(entry.getKey()) : now;
                    long elapsed = Math.max(1, now - oldTime);
                    long speed = Math.max(0, (done - oldBytes) * 1000 / elapsed);
                    lastBytes.put(entry.getKey(), done);
                    lastTime.put(entry.getKey(), now);
                    String state = status == DownloadManager.STATUS_SUCCESSFUL ? "Completed" :
                        status == DownloadManager.STATUS_FAILED ? "Failed" :
                        status == DownloadManager.STATUS_PAUSED ? "Paused — Android will retry" :
                        status == DownloadManager.STATUS_PENDING ? "Queued" : "Downloading";
                    String progress = total > 0 ? String.format(Locale.US, " • %d%%", (done * 100 / total)) : "";
                    String speedText = status == DownloadManager.STATUS_RUNNING ? " • " + human(speed) + "/s" : "";
                    entry.getValue().setText(entry.getValue().getText().toString().split("\\n")[0] +
                        "\\n" + state + progress + speedText + "\n" + human(done) + (total > 0 ? " / " + human(total) : ""));
                }
            } catch (Exception ignored) { }
            finally { if (c != null) c.close(); }
        }
        updateStorage();
    }

    private void updateStorage() {
        try {
            StatFs fs = new StatFs(Environment.getExternalStorageDirectory().getPath());
            long total = fs.getTotalBytes(), free = fs.getAvailableBytes();
            storage.setText("Downloads/JD Downloader\nFree: " + human(free) +
                "   Used: " + human(total-free) + "   Total: " + human(total));
        } catch (Exception e) { storage.setText("Storage information unavailable"); }
    }

    private String human(long n) {
        if (n < 0) return "Unknown";
        if (n < 1024) return n + " B";
        double v = n;
        String[] u = {"B","KB","MB","GB","TB"};
        int i = 0;
        while (v >= 1024 && i < u.length-1) { v /= 1024; i++; }
        return String.format(Locale.US, "%.1f %s", v, u[i]);
    }
    private int dp(int n) { return (int)(n * getResources().getDisplayMetrics().density); }
    private View space(int h) { View v = new View(this); v.setLayoutParams(new LinearLayout.LayoutParams(1, dp(h))); return v; }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(null, 1); return t;
    }
    private Button button(String title) {
        Button b = new Button(this); b.setText(title); b.setTextColor(0xffffffff);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff2764d8));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(50));
        lp.topMargin = dp(10);
        b.setLayoutParams(lp);
        return b;
    }
    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 44 && resultCode == RESULT_OK && data != null) {
            try (java.io.InputStream in = getContentResolver().openInputStream(data.getData());
                 java.util.Scanner scanner = new java.util.Scanner(in).useDelimiter("\\A")) {
                if (scanner.hasNext()) links.setText(scanner.next());
            } catch (Exception e) { Toast.makeText(this, "Could not read text file", Toast.LENGTH_SHORT).show(); }
        }
    }
    @Override protected void onNewIntent(Intent intent) { super.onNewIntent(intent); setIntent(intent); handleIncoming(intent); }
    @Override protected void onDestroy() { handler.removeCallbacks(refresher); super.onDestroy(); }
}
