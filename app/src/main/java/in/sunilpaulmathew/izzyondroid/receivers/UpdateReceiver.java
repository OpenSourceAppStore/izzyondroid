package in.sunilpaulmathew.izzyondroid.receivers;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import in.sunilpaulmathew.izzyondroid.MainActivity;
import in.sunilpaulmathew.izzyondroid.R;
import in.sunilpaulmathew.izzyondroid.utils.AppSettings;
import in.sunilpaulmathew.izzyondroid.utils.Common;
import in.sunilpaulmathew.izzyondroid.utils.PackageData;
import in.sunilpaulmathew.sCommon.Utils.sExecutor;
import in.sunilpaulmathew.sCommon.Utils.sUtils;

/*
 * Created by sunilpaulmathew <sunil.kde@gmail.com> on June 18, 2022
 */
public class UpdateReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        // Update repo information
        new sExecutor() {

            @Override
            public void onPreExecute() {
            }

            @Override
            public void doInBackground() {
                PackageData.acquireRepoData(context);
                if (Common.isUpdateTime(context) && Common.getJSONObject() != null) {
                    sUtils.saveLong("ucTimeStamp", System.currentTimeMillis(), context);
                    AppSettings.configureUpdateCheck(context);
                }
            }

            @Override
            public void onPostExecute() {
                if (AppSettings.isUpdateAvailable(context).size() > 0) {
                    StringBuilder sb = new StringBuilder();
                    for (String apps : AppSettings.isUpdateAvailable(context)) {
                        sb.append("- ").append(apps).append("\n");
                    }
                    Uri mAlarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
                    Intent mIntent = new Intent(context, MainActivity.class);
                    mIntent.putExtra(Common.getUpdateStatus(), "UPDATE_AVAILABLE");
                    mIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    PendingIntent mPendingIntent = PendingIntent.getActivity(context, 0, mIntent, PendingIntent.FLAG_IMMUTABLE);
                    NotificationChannel mNotificationChannel = null;
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                        mNotificationChannel = new NotificationChannel("channel", context.getString(R.string.app_name), NotificationManager.IMPORTANCE_HIGH);
                    }
                    NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(context, "channel");
                    Notification mNotification = mBuilder.setContentTitle(context.getString(R.string.update_available))
                            .setContentText(context.getString(R.string.update_available_message, sb))
                            .setPriority(Notification.PRIORITY_HIGH)
                            .setSmallIcon(android.R.drawable.btn_default)
                            .setStyle(new NotificationCompat.BigTextStyle())
                            .setContentIntent(mPendingIntent)
                            .setOnlyAlertOnce(true)
                            .setSound(mAlarmSound)
                            .setAutoCancel(true)
                            .build();

                    NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        notificationManager.createNotificationChannel(mNotificationChannel);
                    }
                    try {
                        notificationManager.notify(0, mNotification);
                    } catch (NullPointerException ignored) {}
                }
            }
        }.execute();
    }
    
}