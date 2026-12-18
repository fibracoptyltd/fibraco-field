package za.co.fibraco.dailyactions;

import android.content.Context;
import android.widget.RemoteViews;
import org.json.JSONObject;

/** One line: red count, the top item and the mic. */
public class DaWidget1 extends DaWidget {
    @Override int layout() { return R.layout.da_w1; }
    @Override void fill(Context c, RemoteViews v, JSONObject d) {
        setRed(v, d);
        v.setTextViewText(R.id.tv_l1, item(d, 0));
    }
}
