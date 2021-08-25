package in.sunilpaulmathew.izzyondroid.utils;

import android.graphics.drawable.Drawable;

import java.io.Serializable;

/*
 * Created by sunilpaulmathew <sunil.kde@gmail.com> on August 19, 2021
 */
public class SettingsMenuItems implements Serializable {

    private final Drawable mIcon;
    private final String mTitle, mDescription;

    public SettingsMenuItems(Drawable icon, String title, String description) {
        this.mIcon = icon;
        this.mTitle = title;
        this.mDescription = description;
    }

    public Drawable getIcon() {
        return mIcon;
    }

    public String getTitle() {
        return mTitle;
    }

    public String getDescription() {
        return mDescription;
    }

}