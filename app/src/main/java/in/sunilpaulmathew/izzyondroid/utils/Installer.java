package in.sunilpaulmathew.izzyondroid.utils;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.os.AsyncTask;
import android.view.View;
import android.widget.LinearLayout;

import com.google.android.material.textview.MaterialTextView;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.util.Objects;

import in.sunilpaulmathew.izzyondroid.R;
import in.sunilpaulmathew.izzyondroid.activities.InstallerActivity;
import in.sunilpaulmathew.izzyondroid.services.InstallerService;

/*
 * Created by sunilpaulmathew <sunil.kde@gmail.com> on August 19, 2021
 */
public class Installer {

    private static class InstallParams {
        PackageInstaller.SessionParams sessionParams;
    }

    private static ApplicationInfo getAppInfo(String packageName, Context context) {
        try {
            return context.getPackageManager().getApplicationInfo(packageName, PackageManager.GET_META_DATA);
        } catch (Exception ignored) {
        }
        return null;
    }

    public static CharSequence getAppName(String path, Context context) {
        if (getPackageInfo(path, context) != null) {
            return getPackageInfo(path, context).applicationInfo.loadLabel(context.getPackageManager());
        } else {
            return null;
        }
    }

    public static Drawable getAppIcon(String path, Context context) {
        if (getPackageInfo(path, context) != null) {
            return getPackageInfo(path, context).applicationInfo.loadIcon(context.getPackageManager());
        } else {
            return null;
        }
    }

    private static int runInstallCreate(InstallParams installParams, Activity activity) {
        return doCreateSession(installParams.sessionParams, activity);
    }

    private static InstallParams makeInstallParams(long totalSize) {
        final PackageInstaller.SessionParams sessionParams = new PackageInstaller.SessionParams(
                PackageInstaller.SessionParams.MODE_FULL_INSTALL);
        final InstallParams params = new InstallParams();
        params.sessionParams = sessionParams;
        sessionParams.setSize(totalSize);
        return params;
    }

    private static int doCreateSession(PackageInstaller.SessionParams params, Activity activity) {
        int sessionId = 0 ;
        try {
            sessionId = getPackageInstaller(activity).createSession(params);
        } catch (IOException ignored) {
        }
        return sessionId;
    }

    public static int getVersionCode(String packageName, Context context) {
        return context.getPackageManager().getPackageArchiveInfo(getSourceDir(packageName, context), 0).versionCode;
    }

    private static PackageInfo getPackageInfo(String path, Context context) {
        return context.getPackageManager().getPackageArchiveInfo(path, 0);
    }

    private static PackageInstaller getPackageInstaller(Activity activity) {
        return activity.getPackageManager().getPackageInstaller();
    }

    public static String getSourceDir(String packageName, Context context) {
        return Objects.requireNonNull(getAppInfo(packageName, context)).sourceDir;
    }

    private static void doCommitSession(int sessionId, Activity activity) {
        PackageInstaller.Session session = null;
        try {
            try {
                session = getPackageInstaller(activity).openSession(sessionId);
            } catch (IOException ignored) {
            }
            Intent callbackIntent = new Intent(activity, InstallerService.class);
            @SuppressLint("UnspecifiedImmutableFlag") PendingIntent pendingIntent = PendingIntent.getService(activity, 0, callbackIntent, 0);
            assert session != null;
            session.commit(pendingIntent.getIntentSender());
            session.close();
        } finally {
            assert session != null;
            session.close();
        }
    }

    private static void doWriteSession(int sessionId, String path, long sizeBytes, String splitName, Activity activity) {
        PackageInstaller.Session session = null;
        InputStream in = null;
        OutputStream out = null;
        try {
            session = getPackageInstaller(activity).openSession(sessionId);
            if (path != null) {
                in = new FileInputStream(path);
            }
            out = session.openWrite(splitName, 0, sizeBytes);
            byte[] buffer = new byte[65536];
            int c;
            assert in != null;
            while ((c = in.read(buffer)) != -1) {
                out.write(buffer, 0, c);
            }
            session.fsync(out);
        } catch (IOException ignored) {
        } finally {
            try {
                assert out != null;
                out.close();
                assert in != null;
                in.close();
                session.close();
            } catch (IOException ignored) {
            }
        }
    }

    public static void installAPK(File APK, Activity activity) {
        new AsyncTask<Void, Void, Void>() {
            @Override
            protected void onPreExecute() {
                super.onPreExecute();
                Utils.saveString("installationStatus", "waiting", activity);
                Intent installIntent = new Intent(activity, InstallerActivity.class);
                installIntent.putExtra(InstallerActivity.PATH_INTENT, APK.getAbsolutePath());
                activity.startActivity(installIntent);
            }

            @Override
            protected Void doInBackground(Void... voids) {
                int sessionId;
                final InstallParams installParams = makeInstallParams(APK.length());
                sessionId = runInstallCreate(installParams, activity);
                try {
                    runInstallWrite(APK.length(), sessionId, APK.getName(), APK.getAbsolutePath(), activity);
                } catch (NullPointerException ignored) {}
                doCommitSession(sessionId, activity);
                return null;
            }

            @Override
            protected void onPostExecute(Void aVoid) {
                super.onPostExecute(aVoid);
            }
        }.execute();
    }

    public static void installPackage(LinearLayout progress, LinearLayout buttons, MaterialTextView status,
                                      String url, File path, Activity activity) {
        new AsyncTask<Void, Void, Void>() {
            @Override
            protected void onPreExecute() {
                super.onPreExecute();
                Common.isDownloading(true);
                status.setText(activity.getString(R.string.downloading, Common.getAppName()));
                buttons.setVisibility(View.GONE);
                progress.setVisibility(View.VISIBLE);
                if (path.exists()) {
                    path.delete();
                }
            }
            @Override
            protected Void doInBackground(Void... voids) {
                try (InputStream input = new URL(url).openStream();
                     OutputStream output = new FileOutputStream(path)) {
                    byte[] data = new byte[4096];
                    int count;
                    while ((count = input.read(data)) != -1) {
                        output.write(data, 0, count);
                    }
                } catch (Exception ignored) {
                }
                return null;
            }
            @Override
            protected void onPostExecute(Void aVoid) {
                super.onPostExecute(aVoid);
                if (path.exists()) {
                    Installer.installAPK(path, activity);
                    activity.finish();
                } else {
                    progress.setVisibility(View.GONE);
                    buttons.setVisibility(View.VISIBLE);
                    Utils.snackBar(activity.findViewById(android.R.id.content), activity.getString(R.string.download_failed));
                }
                Common.isDownloading(false);
            }
        }.execute();
    }

    private static void runInstallWrite(long size, int sessionId, String splitName, String path, Activity activity) {
        long sizeBytes;
        sizeBytes = size;
        doWriteSession(sessionId, path, sizeBytes, splitName, activity);
    }

}