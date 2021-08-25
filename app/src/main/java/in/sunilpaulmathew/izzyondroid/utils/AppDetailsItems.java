package in.sunilpaulmathew.izzyondroid.utils;

import java.io.Serializable;

/*
 * Created by sunilpaulmathew <sunil.kde@gmail.com> on August 19, 2021
 */
public class AppDetailsItems implements Serializable {

    private final String mTitle, mSummary, mURL;

    public AppDetailsItems(String title, String summary, String url) {
        this.mTitle = title;
        this.mSummary = summary;
        this.mURL = url;
    }

    public String getTitle() {
        return mTitle;
    }

    public String getSummary() {
        return mSummary;
    }

    public String getURL() {
        return mURL;
    }

}