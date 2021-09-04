package in.sunilpaulmathew.izzyondroid;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.textview.MaterialTextView;

import in.sunilpaulmathew.izzyondroid.activities.WelcomeActivity;
import in.sunilpaulmathew.izzyondroid.fragments.CategoryFragment;
import in.sunilpaulmathew.izzyondroid.fragments.InstalledFragment;
import in.sunilpaulmathew.izzyondroid.fragments.LatestFragment;
import in.sunilpaulmathew.izzyondroid.fragments.SettingsFragment;
import in.sunilpaulmathew.izzyondroid.utils.AsyncTasks;
import in.sunilpaulmathew.izzyondroid.utils.Common;
import in.sunilpaulmathew.izzyondroid.utils.PackageData;
import in.sunilpaulmathew.izzyondroid.utils.Utils;

/*
 * Created by sunilpaulmathew <sunil.kde@gmail.com> on August 19, 2021
 */
public class MainActivity extends AppCompatActivity {

    private static boolean mExit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Utils.initializeAppTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView mBottomNav = findViewById(R.id.bottom_navigation);
        LinearLayoutCompat mProgressLayout = findViewById(R.id.progress_layout);
        MaterialTextView mProgressText = findViewById(R.id.progress_text);

        if (Common.getIndexFile(this).exists()) {
            if (Common.getRawRawDate() == null) {
                new AsyncTasks() {

                    @Override
                    public void onPreExecute() {
                        mBottomNav.setVisibility(View.GONE);
                        mProgressLayout.setVisibility(View.VISIBLE);
                        mProgressText.setText(getString(Common.isUpdateTime(MainActivity.this) ?
                                R.string.updating : R.string.loading));
                    }

                    @Override
                    public void doInBackground() {
                        PackageData.acquireRepoData(MainActivity.this);
                    }

                    @Override
                    public void onPostExecute() {
                        if (Common.isUpdateTime(MainActivity.this) && Common.getJSONObject() != null) {
                            Utils.saveLong("ucTimeStamp", System.currentTimeMillis(), MainActivity.this);
                        }
                        mProgressLayout.setVisibility(View.GONE);
                        mBottomNav.setVisibility(View.VISIBLE);
                        mBottomNav.setOnNavigationItemSelectedListener(navListener);
                        if (savedInstanceState == null) {
                            getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                                    new LatestFragment()).commit();
                        }
                    }
                }.execute();
            } else {
                mBottomNav.setOnNavigationItemSelectedListener(navListener);
                if (savedInstanceState == null) {
                    getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                            new LatestFragment()).commit();
                }
            }
        } else {
            Intent intent = new Intent(this, WelcomeActivity.class);
            startActivity(intent);
            finish();
        }

    }

    @SuppressLint("NonConstantResourceId")
    private final BottomNavigationView.OnNavigationItemSelectedListener navListener
            = menuItem -> {
        Fragment selectedFragment = null;

        switch (menuItem.getItemId()) {
            case R.id.nav_latest:
                selectedFragment = new LatestFragment();
                break;
            case R.id.nav_categories:
                selectedFragment = new CategoryFragment();
                break;
            case R.id.nav_installed:
                selectedFragment = new InstalledFragment();
                break;
            case R.id.nav_settings:
                selectedFragment = new SettingsFragment();
                break;
        }

        assert selectedFragment != null;
        getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                selectedFragment).commit();

        return true;
    };

    @Override
    public void onBackPressed() {
        if (mExit) {
            mExit = false;
            super.onBackPressed();
        } else {
            Utils.snackBar(findViewById(android.R.id.content), getString(R.string.press_back));
            mExit = true;
            new Handler().postDelayed(() -> mExit = false, 2000);
        }
    }

}