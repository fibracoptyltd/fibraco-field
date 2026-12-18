package za.co.fibraco.dailyactions;

import android.content.Context;
import android.widget.RemoteViews;
import org.json.JSONObject;

/** Two lines: the counts, then the next pill or injection. */
public class DaWidget2 extends DaWidget {
    @Override int layout() { return R.layout.da_w2; }
    @Override void fill(Context c, RemoteViews v, JSONObject d) {
        setRed(v, d);
        v.setTextViewText(R.id.tv_counts, counts(d));
        v.setTextViewText(R.id.tv_l1, medLine(d));
    }
}
