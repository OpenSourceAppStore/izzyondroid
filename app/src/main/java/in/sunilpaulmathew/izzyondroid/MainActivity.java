package in.sunilpaulmathew.izzyondroid;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.core.app.ActivityCompat;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textview.MaterialTextView;

import java.util.Objects;

import in.sunilpaulmathew.izzyondroid.activities.WelcomeActivity;
import in.sunilpaulmathew.izzyondroid.fragments.CategoryFragment;
import in.sunilpaulmathew.izzyondroid.fragments.InstalledFragment;
import in.sunilpaulmathew.izzyondroid.fragments.LatestFragment;
import in.sunilpaulmathew.izzyondroid.fragments.SettingsFragment;
import in.sunilpaulmathew.izzyondroid.utils.AppSettings;
import in.sunilpaulmathew.izzyondroid.utils.Common;
import in.sunilpaulmathew.izzyondroid.utils.PackageData;
import in.sunilpaulmathew.izzyondroid.utils.ShizukuInstaller;
import in.sunilpaulmathew.sCommon.Adapters.sPagerAdapter;
import in.sunilpaulmathew.sCommon.CommonUtils.sCommonUtils;
import in.sunilpaulmathew.sCommon.CommonUtils.sExecutor;
import in.sunilpaulmathew.sCommon.CrashReporter.sCrashReporter;
import in.sunilpaulmathew.sCommon.ThemeUtils.sThemeUtils;
import rikka.shizuku.Shizuku;

/*
 * Created by sunilpaulmathew <sunil.kde@gmail.com> on August 19, 2021
 */
public class MainActivity extends AppCompatActivity {

    private static boolean mExit;

    @SuppressLint("NonConstantResourceId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        sThemeUtils.initializeAppTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sCrashReporter crashReporter = new sCrashReporter(this);
        crashReporter.setAccentColor(sCommonUtils.getColor(R.color.colorAccent, this));
        crashReporter.setTitleSize(20);
        crashReporter.initialize();

        BottomNavigationView mBottomNav = findViewById(R.id.bottom_navigation);
        LinearLayoutCompat mProgressLayout = findViewById(R.id.progress_layout);
        MaterialTextView mProgressText = findViewById(R.id.progress_text);
        ProgressBar mProgressBar = findViewById(R.id.progress);
        ViewPager mViewPager = findViewById(R.id.view_pager);

        if (Common.getIndexFile(this).exists()) {
            if (Common.getRawData() == null) {
                new sExecutor() {

                    @Override
                    public void onPreExecute() {
                        mBottomNav.setVisibility(View.GONE);
                        mProgressBar.setIndeterminate(false);
                        mProgressLayout.setVisibility(View.VISIBLE);
                        mProgressText.setText(getString(Common.isUpdateTime(MainActivity.this) ?
                                R.string.updating : R.string.loading));
                    }

                    @Override
                    public void doInBackground() {
                        PackageData.acquireRepoData(false, mProgressText, mProgressBar, MainActivity.this);
                    }

                    @Override
                    public void onPostExecute() {
                        mProgressLayout.setVisibility(View.GONE);
                        mProgressBar.setIndeterminate(true);
                        mBottomNav.setVisibility(View.VISIBLE);
                        mViewPager.setAdapter(getAdapter());
                        if (savedInstanceState == null) {
                            mViewPager.setCurrentItem(0);
                        }
                        AppSettings.showUpdateNotification(MainActivity.this);
                    }
                }.execute();
            } else {
                mViewPager.setAdapter(getAdapter());
                String mUpdateStatus = getIntent().getStringExtra(Common.getUpdateStatus());
                if (mUpdateStatus != null && mUpdateStatus.equals("UPDATE_AVAILABLE")) {
                    mViewPager.setCurrentItem(2);
                } else if (savedInstanceState == null) {
                    mViewPager.setCurrentItem(0);
                }
            }

            mBottomNav.setOnItemSelectedListener(
                    menuItem -> {
                        switch (menuItem.getItemId()) {
                            case R.id.nav_latest:
                                mViewPager.setCurrentItem(0);
                                break;
                            case R.id.nav_categories:
                                mViewPager.setCurrentItem(1);
                                break;
                            case R.id.nav_installed:
                                mViewPager.setCurrentItem(2);
                                break;
                            case R.id.nav_settings:
                                mViewPager.setCurrentItem(3);
                                break;
                        }
                        Objects.requireNonNull(mViewPager.getAdapter()).notifyDataSetChanged();
                        return false;
                    }
            );

            mViewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
                @Override
                public void onPageScrolled(final int i, final float v, final int i2) {
                }
                @Override
                public void onPageSelected(int position) {
                    Objects.requireNonNull(mViewPager.getAdapter()).notifyDataSetChanged();
                }

                @Override
                public void onPageScrollStateChanged(final int i) {
                }
            });

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && checkCallingOrSelfPermission(
                    Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                new MaterialAlertDialogBuilder(this)
                        .setCancelable(false)
                        .setIcon(R.mipmap.ic_launcher)
                        .setTitle(getString(R.string.app_name))
                        .setMessage(getString(R.string.notification_permission_message))
                        .setNegativeButton(getString(R.string.cancel), (dialogInterface, i) -> {
                        })
                        .setPositiveButton(getString(R.string.request_permission), (dialogInterface, i) -> ActivityCompat.requestPermissions(
                                this, new String[] {
                                        Manifest.permission.POST_NOTIFICATIONS
                                }, 0)
                        ).show();
            } else {
                if (ShizukuInstaller.isShizukuSupported()) {
                    if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED
                            && sCommonUtils.getBoolean("request_shizuku", true, this)) {
                        new MaterialAlertDialogBuilder(this)
                                .setCancelable(false)
                                .setIcon(R.mipmap.ic_launcher)
                                .setTitle(getString(R.string.app_name))
                                .setMessage(getString(R.string.shizuku_permission_message))
                                .setNegativeButton(getString(R.string.never_show), (dialogInterface, i) -> sCommonUtils.saveBoolean(
                                        "request_shizuku", false, this))
                                .setPositiveButton(getString(R.string.request_permission), (dialogInterface, i) -> Shizuku
                                        .requestPermission(0)
                                ).show();
                    } else {
                        ShizukuInstaller.ensureUserService();
                    }
                }
            }
        } else {
            Intent intent = new Intent(this, WelcomeActivity.class);
            startActivity(intent);
            finish();
        }

    }

    private sPagerAdapter getAdapter() {
        sPagerAdapter mAdapter = new sPagerAdapter(getSupportFragmentManager());
        mAdapter.AddFragment(new LatestFragment(), null);
        mAdapter.AddFragment(new CategoryFragment(), null);
        mAdapter.AddFragment(new InstalledFragment(), null);
        mAdapter.AddFragment(new SettingsFragment(), null);
        return mAdapter;
    }

    @Override
    public void onBackPressed() {
        if (mExit) {
            mExit = false;
            super.onBackPressed();
        } else {
            sCommonUtils.snackBar(findViewById(android.R.id.content), getString(R.string.press_back)).show();
            mExit = true;
            new Handler().postDelayed(() -> mExit = false, 2000);
        }
    }

}