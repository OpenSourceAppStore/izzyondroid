package in.sunilpaulmathew.izzyondroid.utils;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import android.view.View;

import androidx.appcompat.widget.LinearLayoutCompat;

import com.google.android.material.textview.MaterialTextView;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;

import in.sunilpaulmathew.izzyondroid.R;
import in.sunilpaulmathew.izzyondroid.activities.InstallerActivity;
import in.sunilpaulmathew.izzyondroid.services.InstallerService;
import in.sunilpaulmathew.sCommon.Utils.sExecutor;
import in.sunilpaulmathew.sCommon.Utils.sUtils;

/*
 * Created by sunilpaulmathew <sunil.kde@gmail.com> on August 19, 2021
 */
public class Installer {

    private static class InstallParams {
        PackageInstaller.SessionParams sessionParams;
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

    private static PackageInstaller getPackageInstaller(Activity activity) {
        return activity.getPackageManager().getPackageInstaller();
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
        new sExecutor() {

            @Override
            public void onPreExecute() {
                sUtils.saveString("installationStatus", "waiting", activity);
                Intent installIntent = new Intent(activity, InstallerActivity.class);
                installIntent.putExtra(InstallerActivity.PATH_INTENT, APK.getAbsolutePath());
                activity.startActivity(installIntent);
            }

            @Override
            public void doInBackground() {
                int sessionId;
                final InstallParams installParams = makeInstallParams(APK.length());
                sessionId = runInstallCreate(installParams, activity);
                try {
                    runInstallWrite(APK.length(), sessionId, APK.getName(), APK.getAbsolutePath(), activity);
                } catch (NullPointerException ignored) {}
                doCommitSession(sessionId, activity);
            }

            @Override
            public void onPostExecute() {
            }
        }.execute();
    }

    public static void installPackage(LinearLayoutCompat progress, LinearLayoutCompat buttons, MaterialTextView status,
                                      String url, File path, Activity activity) {
        new sExecutor() {

            @Override
            public void onPreExecute() {
                Common.isDownloading(true);
                status.setText(activity.getString(R.string.downloading, Common.getAppName()));
                buttons.setVisibility(View.GONE);
                progress.setVisibility(View.VISIBLE);
                if (path.exists()) {
                    path.delete();
                }
            }

            @Override
            public void doInBackground() {
                try (InputStream input = new URL(url).openStream();
                     OutputStream output = new FileOutputStream(path)) {
                    byte[] data = new byte[4096];
                    int count;
                    while ((count = input.read(data)) != -1) {
                        output.write(data, 0, count);
                    }
                } catch (Exception ignored) {
                }
            }

            @Override
            public void onPostExecute() {
                if (path.exists()) {
                    Installer.installAPK(path, activity);
                    activity.finish();
                } else {
                    progress.setVisibility(View.GONE);
                    buttons.setVisibility(View.VISIBLE);
                    sUtils.snackBar(activity.findViewById(android.R.id.content), activity.getString(R.string.download_failed)).show();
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