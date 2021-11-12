package in.sunilpaulmathew.izzyondroid.utils;

import android.app.Activity;
import android.os.Build;
import android.text.Html;

import in.sunilpaulmathew.izzyondroid.R;
import in.sunilpaulmathew.sCommon.Utils.sUtils;

/*
 * Created by sunilpaulmathew <sunil.kde@gmail.com> on August 19, 2021
 */
public class Utils {

    public static CharSequence fromHtml(String text) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return Html.fromHtml(text, Html.FROM_HTML_MODE_LEGACY);
        } else {
            return Html.fromHtml(text);
        }
    }

    public static String getAppTheme(Activity activity) {
        switch (sUtils.getInt("appTheme", 0, activity)) {
            case 1:
                return activity.getString(R.string.dark);
            case 2:
                return activity.getString(R.string.light);
            default:
                return activity.getString(R.string.auto);
        }
    }

}