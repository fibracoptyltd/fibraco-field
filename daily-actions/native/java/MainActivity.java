package za.co.fibraco.dailyactions;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onPause() {
        super.onPause();
        // what you ticked or added shows on the home screen widgets straight away
        DaWidget.refreshAll(this);
    }
}
