package za.co.fibraco.dailyactions;

import android.content.Context;
import android.widget.RemoteViews;
import org.json.JSONObject;

/** Full page: counts, the next pill or injection, and up to eight red and orange items. */
public class DaWidget4 extends DaWidget {
    static final int[] LINES = { R.id.tv_l1, R.id.tv_l2, R.id.tv_l3, R.id.tv_l4, R.id.tv_l5, R.id.tv_l6, R.id.tv_l7, R.id.tv_l8 };
    @Override int layout() { return R.layout.da_w4; }
    @Override void fill(Context c, RemoteViews v, JSONObject d) {
        setRed(v, d);
        v.setTextViewText(R.id.tv_counts, counts(d));
        v.setTextViewText(R.id.tv_med, medLine(d));
        for (int i = 0; i < LINES.length; i++) v.setTextViewText(LINES[i], item(d, i));
        String last = d.optString("last", "");
        v.setTextViewText(R.id.tv_foot, last.length() >= 16 ? "Mail checked " + checked(last) : "");
    }
    static String checked(String iso) {
        try {
            java.text.SimpleDateFormat in = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.US);
            in.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
            java.util.Date dt = in.parse(iso.substring(0, 19));
            java.text.SimpleDateFormat dayF = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US);
            dayF.setTimeZone(SA);
            java.text.SimpleDateFormat out = new java.text.SimpleDateFormat(dayF.format(dt).equals(today()) ? "HH'h'mm" : "d MMM HH'h'mm", new java.util.Locale("en", "ZA"));
            out.setTimeZone(SA);
            return out.format(dt);
        } catch (Exception e) { return ""; }
    }
}
