package in.sunilpaulmathew.izzyondroid.utils;

import android.content.Context;
import android.os.AsyncTask;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/*
 * Created by sunilpaulmathew <sunil.kde@gmail.com> on August 19, 2021
 */
public class PackageData {

    private static JSONObject mJSONObject = null;

    public PackageData() {
    }

    public static List<RecyclerViewItems> getRawData() {
        JSONArray mPhoneScreenshots = null;
        List<RecyclerViewItems> mData = new ArrayList<>();
        String mTitle, mImageUrl;
        try {
            for (int i = 0; i < Objects.requireNonNull(getApps()).length(); i++) {
                try {
                    JSONObject apps = Objects.requireNonNull(getApps()).getJSONObject(i);
                    if (getAppName(apps.toString()) != null) {
                        mTitle = getAppName(apps.toString());
                    } else {
                        mTitle = getName(apps.toString());
                    }
                    if (getIcon(apps.toString()) != null) {
                        mImageUrl = "https://apt.izzysoft.de/fdroid/repo/icons/" + getIcon(apps.toString());
                    } else {
                        mImageUrl = "https://android.izzysoft.de/frepo/" + getAppPackageName(apps.toString()) + "/en-US/icon.png";
                    }
                    if (getScreenshots(apps.toString()) != null) {
                        mPhoneScreenshots = getScreenshots(apps.toString());
                    }
                    mData.add(new RecyclerViewItems(
                            apps,
                            getAuthorName(apps.toString()),
                            getAuthorEmail(apps.toString()),
                            getAuthorWebsite(apps.toString()),
                            getAppDescription(apps.toString()),
                            getDonationLink(apps.toString()),
                            getLicense(apps.toString()),
                            getAddedDate(apps.toString()),
                            getLastUpdated(apps.toString()),
                            getAppPackageName(apps.toString()),
                            getSourceCode(apps.toString()),
                            getSummary(apps.toString()),
                            mTitle,
                            mImageUrl,
                            getSuggestedVersion(apps.toString()),
                            mPhoneScreenshots));
                } catch (JSONException ignored) {
                }
            }
        } catch (NullPointerException ignored) {}
        return mData;
    }

    public static boolean isCategoryApp(String category, JSONArray array) {
        for (int i = 0; i < array.length(); i++) {
            try {
                if (array.get(i).equals(category)) {
                    return true;
                }
            } catch (JSONException ignored) {
            }
        }
        return false;
    }

    public static JSONObject getJSONObject() {
        return mJSONObject;
    }

    private static JSONArray getApps() {
        if (mJSONObject != null) {
            try {
                return mJSONObject.getJSONArray("apps");
            } catch (JSONException ignored) {
            }
        }
        return null;
    }

    static JSONArray getCategories(String string) {
        if (string != null) {
            try {
                return new JSONObject(string).getJSONArray("categories");
            } catch (JSONException ignored) {
            }
        }
        return null;
    }

    private static long getAddedDate(String string) {
        try {
            return new JSONObject(string).getLong("added");
        } catch (JSONException ignored) {
        }
        return 0;
    }

    private static String getDonationLink(String string) {
        try {
            return new JSONObject(string).getString("donate");
        } catch (JSONException ignored) {
        }
        return null;
    }

    private static long getLastUpdated(String string) {
        try {
            return new JSONObject(string).getLong("lastUpdated");
        } catch (JSONException ignored) {
        }
        return 0;
    }

    private static JSONArray getScreenshots(String string) {
        if (getEnglish(string) != null) {
            try {
                return new JSONObject(Objects.requireNonNull(getEnglish(string))).getJSONArray("phoneScreenshots");
            } catch (JSONException ignored) {
            }
        }
        return null;
    }

    private static String getSourceCode(String string) {
        try {
            return new JSONObject(string).getString("sourceCode");
        } catch (JSONException ignored) {
        }
        return null;
    }

    private static String getSummary(String string) {
        try {
            return new JSONObject(Objects.requireNonNull(getEnglish(string))).getString("summary");
        } catch (JSONException ignored) {
        }
        return null;
    }

    private static String getAppDescription(String string) {
        try {
            return new JSONObject(Objects.requireNonNull(getEnglish(string))).getString("description");
        } catch (JSONException ignored) {
        }
        return null;
    }

    private static String getSuggestedVersion(String string) {
        try {
            return new JSONObject(string).getString("suggestedVersionCode");
        } catch (JSONException ignored) {
        }
        return null;
    }

    private static String getAppName(String string) {
        try {
            return new JSONObject(string).getString("name");
        } catch (JSONException ignored) {
        }
        return null;
    }

    private static String getAuthorName(String string) {
        try {
            return new JSONObject(string).getString("authorName");
        } catch (JSONException ignored) {
        }
        return null;
    }

    private static String getAuthorEmail(String string) {
        try {
            return new JSONObject(string).getString("authorEmail");
        } catch (JSONException ignored) {
        }
        return null;
    }

    private static String getAuthorWebsite(String string) {
        try {
            return new JSONObject(string).getString("authorWebSite");
        } catch (JSONException ignored) {
        }
        return null;
    }

    private static String getLicense(String string) {
        try {
            return new JSONObject(string).getString("license");
        } catch (JSONException ignored) {
        }
        return null;
    }

    private static String getAppPackageName(String string) {
        try {
            return new JSONObject(string).getString("packageName");
        } catch (JSONException ignored) {
        }
        return null;
    }

    private static String getIcon(String string) {
        try {
            return new JSONObject(string).getString("icon");
        } catch (JSONException ignored) {
        }
        return null;
    }

    private static String getLocalizations(String string) {
        try {
            return new JSONObject(string).getString("localized");
        } catch (JSONException ignored) {
        }
        return null;
    }

    private static String getEnglish(String string) {
        try {
            return new JSONObject(Objects.requireNonNull(getLocalizations(string))).getString("en-US");
        } catch (JSONException ignored) {
        }
        return null;
    }

    private static String getName(String string) {
        try {
            return new JSONObject(Objects.requireNonNull(getEnglish(string))).getString("name");
        } catch (JSONException ignored) {
        }
        return null;
    }

    private static String readAll(Reader rd) throws IOException {
        StringBuilder sb = new StringBuilder();
        int cp;
        while ((cp = rd.read()) != -1) {
            sb.append((char) cp);
        }
        return sb.toString();
    }

    public static void setJSONObject(String jsonData) {
        try {
            mJSONObject = new JSONObject(jsonData);
        } catch (JSONException ignored) {
        }
    }

    private static void parseJSON(Context context) {
        new AsyncTask<Void, Void, Void>() {
            private long ucTimeStamp;
            private int interval;
            protected void onPreExecute() {
                ucTimeStamp = Utils.getLong("ucTimeStamp", 0, context);
                interval = Utils.getInt("updateInterval", 24, context) * 60 * 60 * 1000;
            }
            @Override
            protected Void doInBackground(Void... voids) {
                if (System.currentTimeMillis() > ucTimeStamp + interval) {
                    try (InputStream is = new URL("https://gitlab.com/IzzyOnDroid/iodrepo_binary_transparency_log/-/raw/master/repo/index-v1.json?inline=false").openStream()) {
                        BufferedReader rd = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
                        String jsonText = readAll(rd);
                        mJSONObject = new JSONObject(jsonText);
                    } catch (JSONException | IOException ignored) {
                    }
                }
                return null;
            }
            @Override
            protected void onPostExecute(Void aVoid) {
                super.onPostExecute(aVoid);
                if (getJSONObject() != null) {
                    Utils.saveLong("ucTimeStamp", System.currentTimeMillis(), context);
                    Utils.create(getJSONObject().toString(), new File(context.getCacheDir(), "index.json"));
                }
            }
        }.execute();
    }

    public void initialize(Context context) {
        parseJSON(context);
    }

}