package in.sunilpaulmathew.izzyondroid.utils;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.ProgressBar;

import androidx.appcompat.widget.LinearLayoutCompat;

import com.google.android.material.textview.MaterialTextView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;

import in.sunilpaulmathew.izzyondroid.R;
import in.sunilpaulmathew.izzyondroid.activities.InstallerActivity;
import in.sunilpaulmathew.izzyondroid.services.InstallerService;
import in.sunilpaulmathew.sCommon.Utils.sExecutor;
import in.sunilpaulmathew.sCommon.Utils.sInstallerParams;
import in.sunilpaulmathew.sCommon.Utils.sInstallerUtils;
import in.sunilpaulmathew.sCommon.Utils.sUtils;

/*
 * Created by sunilpaulmathew <sunil.kde@gmail.com> on August 19, 2021
 */
public class Installer {

    private static Intent getCallbackIntent(Context context) {
        return new Intent(context, InstallerService.class);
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
                if (ShizukuInstaller.isShizukuInstallation()) {
                    ShizukuInstaller.installAPK(APK, activity);
                } else {
                    int sessionId;
                    final sInstallerParams installParams = sInstallerUtils.makeInstallParams(APK.length());
                    sessionId = sInstallerUtils.runInstallCreate(installParams, activity);
                    try {
                        sInstallerUtils.runInstallWrite(APK.length(), sessionId, APK.getName(), APK.getAbsolutePath(), activity);
                    } catch (NullPointerException ignored) {
                    }
                    sInstallerUtils.doCommitSession(sessionId, getCallbackIntent(activity), activity);
                }
            }

            @Override
            public void onPostExecute() {
                if (ShizukuInstaller.isShizukuInstallation()) {
                    ShizukuInstaller.destroyProcess();
                }
            }
        }.execute();
    }

    public static void installPackage(LinearLayoutCompat progress, LinearLayoutCompat buttons, ProgressBar progressBar,
                                      MaterialTextView status, String url, File path, Activity activity) {
        new sExecutor() {

            @Override
            public void onPreExecute() {
                Common.isDownloading(true);
                status.setText(activity.getString(R.string.downloading, Common.getAppName()));
                buttons.setVisibility(View.GONE);
                progress.setVisibility(View.VISIBLE);
                if (path.exists()) {
                    sUtils.delete(path);
                }
            }

            @Override
            public void doInBackground() {
                try (FileOutputStream output = new FileOutputStream(path)) {
                    URL apkURL = new URL(url);
                    URLConnection connection = apkURL.openConnection();
                    connection.connect();
                    progressBar.setMax(connection.getContentLength());
                    InputStream input = apkURL.openStream();
                    byte[] data = new byte[4096];
                    int count;
                    while ((count = input.read(data)) != -1) {
                        output.write(data, 0, count);
                        progressBar.setProgress((int) path.length());
                    }
                } catch (IOException ignored) {}
            }

            @Override
            public void onPostExecute() {
                if (path.exists()) {
                    installAPK(path, activity);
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

}