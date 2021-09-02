package in.sunilpaulmathew.izzyondroid.utils;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;
import android.view.View;
import android.widget.LinearLayout;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import in.sunilpaulmathew.izzyondroid.adapters.CategoryAppsAdapter;
import in.sunilpaulmathew.izzyondroid.adapters.LatestAppsAdapter;

/*
 * Created by sunilpaulmathew <sunil.kde@gmail.com> on August 19, 2021
 */
public class RecyclerViewData {

    private static int getOrientation(Activity activity) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && activity.isInMultiWindowMode() ?
                Configuration.ORIENTATION_PORTRAIT : activity.getResources().getConfiguration().orientation;
    }

    public static int getSpanCount(int lSpan, int pSpan, Activity activity) {
        return getOrientation(activity) == Configuration.ORIENTATION_LANDSCAPE ? lSpan : pSpan;
    }

    public static List<RecyclerViewItems> getCategories(String category) {
        List<RecyclerViewItems> mData = new ArrayList<>();
        for (RecyclerViewItems item : Common.getRawRawDate()) {
            if (PackageData.isCategoryApp(category, PackageData.getCategories(item.getRawData().toString()))) {
                mData.add(item);
            }
        }
        return mData;
    }

    public static List<RecyclerViewItems> getDeveloperApps() {
        List<RecyclerViewItems> mData = new ArrayList<>();
        try {
            for (RecyclerViewItems item : Common.getRawRawDate()) {
                if (item.getAuthorName().equals(Common.getAuthorName())) {
                    mData.add(item);
                }
            }
        } catch (NullPointerException ignored) {}
        return mData;
    }

    public static List<RecyclerViewItems> getLatest(Context context) {
        List<RecyclerViewItems> mData = new ArrayList<>();
        long timeFrame = Utils.getLong("latestTimeFrame", 240, context);
        for (RecyclerViewItems item : Common.getRawRawDate()) {
            if (System.currentTimeMillis() < timeFrame * 60 * 60 * 1000 + item.getLastUpdated()) {
                mData.add(item);
            }
        }
        return mData;
    }

    public static List<RecyclerViewItems> getInstalled(Activity activity) {
        List<RecyclerViewItems> mData = new ArrayList<>();
        for (RecyclerViewItems item : Common.getRawRawDate()) {
            if (Utils.isPackageInstalled(item.getPackageName(), activity)) {
                mData.add(item);
            }
        }
        return mData;
    }

    public static List<RecyclerViewItems> getSearchData() {
        List<RecyclerViewItems> mData = new ArrayList<>();
        for (RecyclerViewItems item : Common.getRawRawDate()) {
            if (Common.getSearchText() != null) {
                if (Common.isTextMatched(item.getTitle())) {
                    mData.add(item);
                }
            } else {
                mData.add(item);
            }
        }
        return mData;
    }

    public static List<String> getCategories() {
        List<String> mData = new ArrayList<>();
        mData.add("System");
        mData.add("Multimedia");
        mData.add("Automation");
        mData.add("Connectivity");
        mData.add("Science & Education");
        mData.add("Phone & SMS");
        mData.add("Development");
        mData.add("Security");
        mData.add("Internet");
        mData.add("Reading");
        mData.add("Office");
        mData.add("Games");
        mData.add("Food");
        return mData;
    }

    public static void loadCategories(String category, LinearLayout layout, RecyclerView recyclerView, Activity activity) {
        new AsyncTasks() {

            @Override
            public void onPreExecute() {
                layout.setVisibility(View.VISIBLE);
            }

            @Override
            public void doInBackground() {
                if (Common.getJSONObject() == null) {
                    Common.setJSONObject(Utils.read(Common.getIndexFile(activity).getAbsolutePath()));
                }
            }

            @Override
            public void onPostExecute() {
                recyclerView.setAdapter(new CategoryAppsAdapter(RecyclerViewData.getCategories(category)));
                layout.setVisibility(View.GONE);
            }
        }.execute();
    }

    public static void loadDeveloperApps(LinearLayout layout, RecyclerView recyclerView, Activity activity) {
        new AsyncTasks() {

            @Override
            public void onPreExecute() {
                layout.setVisibility(View.VISIBLE);
            }

            @Override
            public void doInBackground() {
                if (Common.getJSONObject() == null) {
                    Common.setJSONObject(Utils.read(Common.getIndexFile(activity).getAbsolutePath()));
                }
            }

            @Override
            public void onPostExecute() {
                recyclerView.setAdapter(new CategoryAppsAdapter(RecyclerViewData.getDeveloperApps()));
                layout.setVisibility(View.GONE);
            }
        }.execute();
    }

    public static void loadInstalledApps(LinearLayout layout, RecyclerView recyclerView, Activity activity) {
        new AsyncTasks() {

            @Override
            public void onPreExecute() {
                layout.setVisibility(View.VISIBLE);
            }

            @Override
            public void doInBackground() {
                if (Common.getJSONObject() == null) {
                    Common.setJSONObject(Utils.read(Common.getIndexFile(activity).getAbsolutePath()));
                }
            }

            @Override
            public void onPostExecute() {
                recyclerView.setAdapter(new LatestAppsAdapter(RecyclerViewData.getInstalled(activity)));
                layout.setVisibility(View.GONE);
            }
        }.execute();
    }

    public static void loadLatestApps(LinearLayout layout, RecyclerView recyclerView, Activity activity) {
        new AsyncTasks() {

            @Override
            public void onPreExecute() {
                layout.setVisibility(View.VISIBLE);
            }

            @Override
            public void doInBackground() {
                if (Common.getJSONObject() == null) {
                    Common.setJSONObject(Utils.read(Common.getIndexFile(activity).getAbsolutePath()));
                }
            }

            @Override
            public void onPostExecute() {
                recyclerView.setAdapter(new LatestAppsAdapter(RecyclerViewData.getLatest(activity)));
                layout.setVisibility(View.GONE);
            }
        }.execute();
    }

}