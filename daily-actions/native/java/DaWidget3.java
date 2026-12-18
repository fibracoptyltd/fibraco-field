package za.co.fibraco.dailyactions;

import android.content.Context;
import android.widget.RemoteViews;
import org.json.JSONObject;

/** Three lines: the counts and the top two items. */
public class DaWidget3 extends DaWidget {
    @Override int layout() { return R.layout.da_w3; }
    @Override void fill(Context c, RemoteViews v, JSONObject d) {
        setRed(v, d);
        v.setTextViewText(R.id.tv_counts, counts(d));
        v.setTextViewText(R.id.tv_l1, item(d, 0));
        v.setTextViewText(R.id.tv_l2, item(d, 1));
    }
}
