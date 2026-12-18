package za.co.fibraco.dailyactions;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/** Home screen widgets of Daily Actions. Four sizes share this code: one line, two lines, three lines and a full page. */
public abstract class DaWidget extends AppWidgetProvider {
    static final String SB = "https://ahbcixfknqgqvmauhnyo.supabase.co";
    static final String ANON = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImFoYmNpeGZrbnFncXZtYXVobnlvIiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTIxNzI0NDMsImV4cCI6MjEwNzc0ODQ0M30.n58qy_PcGFoi9-JGzUecra9ggxUn_Yprsg9kO_2M02c";
    static final Class<?>[] ALL = { DaWidget1.class, DaWidget2.class, DaWidget3.class, DaWidget4.class };
    static final int RED = Color.parseColor("#C8102E"), ORANGE = Color.parseColor("#C2410C"), BLUE = Color.parseColor("#1D5FA8"), MED = Color.parseColor("#6D28D9"), SOFT = Color.parseColor("#5A6573");
    static final TimeZone SA = TimeZone.getTimeZone("Africa/Johannesburg");

    abstract int layout();
    abstract void fill(Context c, RemoteViews v, JSONObject d) throws Exception;

    /** Ask every Daily Actions widget on the home screen to load again. */
    public static void refreshAll(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        for (Class<?> cls : ALL) {
            int[] ids = m.getAppWidgetIds(new ComponentName(c, cls));
            if (ids == null || ids.length == 0) continue;
            Intent i = new Intent(c, cls);
            i.setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
            i.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
            c.sendBroadcast(i);
        }
    }

    @Override
    public void onUpdate(final Context c, final AppWidgetManager m, final int[] ids) {
        final PendingResult pr = goAsync();
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject d = load(c);
                    for (int id : ids) {
                        RemoteViews v = new RemoteViews(c.getPackageName(), layout());
                        wire(c, v);
                        try {
                            if (d == null) message(v, "No connection yet. Tap to open.");
                            else if (d.has("error")) message(v, "Open Daily Actions and sign in.");
                            else fill(c, v, d);
                        } catch (Exception e) {
                            message(v, "Tap to open Daily Actions.");
                        }
                        m.updateAppWidget(id, v);
                    }
                } finally {
                    pr.finish();
                }
            }
        }).start();
    }

    /** Fetch the widget data. Keeps the last good answer for when the phone is offline. */
    static JSONObject load(Context c) {
        SharedPreferences cap = c.getSharedPreferences("CapacitorStorage", Context.MODE_PRIVATE);
        SharedPreferences own = c.getSharedPreferences("DaWidget", Context.MODE_PRIVATE);
        String token = cap.getString("da_token", null);
        if (token == null || token.length() < 40) {
            try { return new JSONObject("{\"error\":\"signin\"}"); } catch (Exception e) { return null; }
        }
        HttpURLConnection con = null;
        try {
            con = (HttpURLConnection) new URL(SB + "/rest/v1/rpc/da_widget").openConnection();
            con.setConnectTimeout(12000);
            con.setReadTimeout(15000);
            con.setRequestMethod("POST");
            con.setDoOutput(true);
            con.setRequestProperty("Content-Type", "application/json");
            con.setRequestProperty("apikey", ANON);
            con.setRequestProperty("Authorization", "Bearer " + ANON);
            JSONObject body = new JSONObject();
            body.put("p_token", token);
            OutputStream os = con.getOutputStream();
            os.write(body.toString().getBytes(StandardCharsets.UTF_8));
            os.close();
            if (con.getResponseCode() != 200) throw new Exception("http " + con.getResponseCode());
            InputStream is = con.getInputStream();
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) > 0) bo.write(buf, 0, n);
            is.close();
            String s = new String(bo.toByteArray(), StandardCharsets.UTF_8);
            JSONObject d = new JSONObject(s);
            if (!d.has("error")) own.edit().putString("last", s).apply();
            return d;
        } catch (Exception e) {
            String s = own.getString("last", null);
            try { return s == null ? null : new JSONObject(s); } catch (Exception x) { return null; }
        } finally {
            if (con != null) con.disconnect();
        }
    }

    /** Tapping the widget opens the app. The mic button opens it straight into Talk. */
    static void wire(Context c, RemoteViews v) {
        Intent open = c.getPackageManager().getLaunchIntentForPackage(c.getPackageName());
        if (open != null) {
            PendingIntent pi = PendingIntent.getActivity(c, 10, open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            v.setOnClickPendingIntent(R.id.root, pi);
        }
        Intent talk = new Intent(Intent.ACTION_VIEW, Uri.parse("dailyactions://talk"));
        talk.setPackage(c.getPackageName());
        talk.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent ti = PendingIntent.getActivity(c, 11, talk, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        v.setOnClickPendingIntent(R.id.btn_talk, ti);
    }

    void message(RemoteViews v, String text) {
        v.setTextViewText(R.id.tv_red, "Actions");
        v.setTextColor(R.id.tv_red, SOFT);
        v.setTextViewText(R.id.tv_l1, text);
    }

    // ---------- pieces the four sizes share ----------
    static String today() {
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        f.setTimeZone(SA);
        return f.format(new Date());
    }

    static String day(String iso) {
        if (iso == null || iso.length() < 10 || iso.equals("null")) return "";
        try {
            SimpleDateFormat in = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            in.setTimeZone(SA);
            Date d = in.parse(iso.substring(0, 10));
            String t = today();
            Calendar cal = Calendar.getInstance(SA);
            cal.setTime(in.parse(t));
            cal.add(Calendar.DAY_OF_MONTH, 1);
            String tomorrow = in.format(cal.getTime());
            String k = iso.substring(0, 10);
            if (k.equals(t)) return "Today";
            if (k.equals(tomorrow)) return "Tomorrow";
            if (k.compareTo(t) < 0) return "Overdue";
            SimpleDateFormat out = new SimpleDateFormat("EEE d MMM", new Locale("en", "ZA"));
            out.setTimeZone(SA);
            return out.format(d);
        } catch (Exception e) {
            return "";
        }
    }

    static String redText(JSONObject d) {
        int r = d.optInt("red");
        return r == 0 ? "Nothing red" : r + " red";
    }

    static String counts(JSONObject d) {
        return d.optInt("orange") + " orange · " + d.optInt("blue") + " blue · " + d.optInt("wait") + " waiting";
    }

    static int colorOf(String lvl) {
        if ("red".equals(lvl)) return RED;
        if ("orange".equals(lvl)) return ORANGE;
        return BLUE;
    }

    /** One action line: a coloured dot, the title and the due day. */
    static CharSequence itemLine(JSONObject it) {
        SpannableStringBuilder b = new SpannableStringBuilder();
        int s = b.length();
        b.append("● ");
        b.setSpan(new ForegroundColorSpan(colorOf(it.optString("lvl"))), s, b.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        b.append(it.optString("t"));
        String due = day(it.optString("due", null));
        if (due.length() > 0) {
            int ds = b.length();
            b.append("  ").append(due);
            b.setSpan(new ForegroundColorSpan("Overdue".equals(due) ? RED : SOFT), ds, b.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return b;
    }

    static CharSequence item(JSONObject d, int i) {
        JSONArray a = d.optJSONArray("items");
        if (a == null || i >= a.length()) return i == 0 ? "Nothing red or orange right now" : "";
        JSONObject it = a.optJSONObject(i);
        return it == null ? "" : itemLine(it);
    }

    /** The next pill or injection that is not ticked yet. */
    static CharSequence medLine(JSONObject d) {
        JSONArray a = d.optJSONArray("meds");
        if (a == null || a.length() == 0) return "";
        JSONObject best = null;
        String bestKey = null;
        for (int i = 0; i < a.length(); i++) {
            JSONObject m = a.optJSONObject(i);
            if (m == null || m.optBoolean("taken")) continue;
            String k = m.optString("due") + m.optString("time");
            if (bestKey == null || k.compareTo(bestKey) < 0) { best = m; bestKey = k; }
        }
        SpannableStringBuilder b = new SpannableStringBuilder();
        if (best == null) {
            b.append("Pills and injections done ✓");
            return b;
        }
        int s = b.length();
        b.append("💊 ").append(best.optString("name"));
        b.setSpan(new StyleSpan(Typeface.BOLD), s, b.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        b.setSpan(new ForegroundColorSpan(MED), s, b.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        String when = day(best.optString("due"));
        if ("Overdue".equals(when)) when = "Due";
        b.append("  ").append(when).append(" ").append(best.optString("time").replace(":", "h"));
        if (best.optBoolean("overdue")) {
            int o = b.length();
            b.append(" · not taken");
            b.setSpan(new ForegroundColorSpan(RED), o, b.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return b;
    }

    static void setRed(RemoteViews v, JSONObject d) {
        v.setTextViewText(R.id.tv_red, redText(d));
        v.setTextColor(R.id.tv_red, d.optInt("red") > 0 ? RED : Color.parseColor("#2E7D32"));
    }
}
