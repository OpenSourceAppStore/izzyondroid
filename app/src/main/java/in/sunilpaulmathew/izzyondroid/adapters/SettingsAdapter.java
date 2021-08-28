package in.sunilpaulmathew.izzyondroid.adapters;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textview.MaterialTextView;

import java.util.List;

import in.sunilpaulmathew.izzyondroid.R;
import in.sunilpaulmathew.izzyondroid.utils.AsyncTasks;
import in.sunilpaulmathew.izzyondroid.utils.Common;
import in.sunilpaulmathew.izzyondroid.utils.PackageData;
import in.sunilpaulmathew.izzyondroid.utils.SettingsMenuItems;
import in.sunilpaulmathew.izzyondroid.utils.Utils;

/*
 * Created by sunilpaulmathew <sunil.kde@gmail.com> on August 19, 2021
 */
public class SettingsAdapter extends RecyclerView.Adapter<SettingsAdapter.ViewHolder> {

    private static List<SettingsMenuItems> data;
    public SettingsAdapter(List<SettingsMenuItems> data){
        SettingsAdapter.data = data;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View rowItem = LayoutInflater.from(parent.getContext()).inflate(R.layout.rv_searching, parent, false);
        return new ViewHolder(rowItem);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        try {
            holder.mName.setText(data.get(position).getTitle());
            holder.mSummary.setText(data.get(position).getDescription());
            holder.mIcon.setImageDrawable(data.get(position).getIcon());
            holder.mIcon.setColorFilter(holder.mIcon.getContext().getResources().getColor(R.color.colorAccent));
        } catch (IndexOutOfBoundsException | NullPointerException ignored) {}
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private final AppCompatImageView mIcon;
        private final MaterialTextView mName, mSummary;
        private final ProgressBar mProgress;

        public ViewHolder(View view) {
            super(view);
            view.setOnClickListener(this);
            this.mIcon = view.findViewById(R.id.icon);
            this.mName = view.findViewById(R.id.title);
            this.mSummary = view.findViewById(R.id.description);
            this.mProgress = view.findViewById(R.id.progress);
        }

        @SuppressLint("StringFormatMatches")
        @Override
        public void onClick(View view) {
            switch (getAdapterPosition()) {
                case 0:
                    new MaterialAlertDialogBuilder(view.getContext()).setItems(view.getContext().getResources().getStringArray(
                            R.array.app_theme), (dialogInterface, i) -> {
                        switch (i) {
                            case 0:
                                Utils.saveInt("appTheme", 0, view.getContext());
                                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                                break;
                            case 1:
                                Utils.saveInt("appTheme", 1, view.getContext());
                                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                                break;
                            case 2:
                                Utils.saveInt("appTheme", 2, view.getContext());
                                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                                break;
                        }
                    }).setOnDismissListener(dialogInterface -> {
                    }).show();
                    break;
                case 1:
                    new MaterialAlertDialogBuilder(view.getContext()).setItems(view.getContext().getResources().getStringArray(
                            R.array.update_interval), (dialogInterface, i) -> {
                        switch (i) {
                            case 0:
                                Utils.saveInt("updateInterval", 0, view.getContext());
                                mSummary.setText(view.getContext().getString(R.string.update_check_interval_summary, "0"));
                                break;
                            case 1:
                                Utils.saveInt("updateInterval", 1, view.getContext());
                                mSummary.setText(view.getContext().getString(R.string.update_check_interval_summary, "1"));
                                break;
                            case 2:
                                Utils.saveInt("updateInterval", 3, view.getContext());
                                mSummary.setText(view.getContext().getString(R.string.update_check_interval_summary, "3"));
                                break;
                            case 3:
                                Utils.saveInt("updateInterval", 6, view.getContext());
                                mSummary.setText(view.getContext().getString(R.string.update_check_interval_summary, "6"));
                                break;
                            case 4:
                                Utils.saveInt("updateInterval", 12, view.getContext());
                                mSummary.setText(view.getContext().getString(R.string.update_check_interval_summary, "12"));
                                break;
                            case 5:
                                Utils.saveInt("updateInterval", 24, view.getContext());
                                mSummary.setText(view.getContext().getString(R.string.update_check_interval_summary, "24"));
                                break;
                            case 6:
                                Utils.saveInt("updateInterval", 48, view.getContext());
                                mSummary.setText(view.getContext().getString(R.string.update_check_interval_summary, "48"));
                                break;
                        }
                    }).setOnDismissListener(dialogInterface -> {
                    }).show();
                    break;
                case 2:
                    new MaterialAlertDialogBuilder(view.getContext()).setItems(view.getContext().getResources().getStringArray(
                            R.array.timeframe_latest), (dialogInterface, i) -> {
                        switch (i) {
                            case 0:
                                Utils.saveLong("latestTimeFrame", 24, view.getContext());
                                mSummary.setText(view.getContext().getString(R.string.update_check_interval_summary, "24"));
                                break;
                            case 1:
                                Utils.saveLong("latestTimeFrame", 48, view.getContext());
                                mSummary.setText(view.getContext().getString(R.string.update_check_interval_summary, "48"));
                                break;
                            case 2:
                                Utils.saveLong("latestTimeFrame", 72, view.getContext());
                                mSummary.setText(view.getContext().getString(R.string.update_check_interval_summary, "72"));
                                break;
                            case 3:
                                Utils.saveLong("latestTimeFrame", 96, view.getContext());
                                mSummary.setText(view.getContext().getString(R.string.update_check_interval_summary, "96"));
                                break;
                            case 4:
                                Utils.saveLong("latestTimeFrame", 120, view.getContext());
                                mSummary.setText(view.getContext().getString(R.string.update_check_interval_summary, "120"));
                                break;
                            case 5:
                                Utils.saveLong("latestTimeFrame", 240, view.getContext());
                                mSummary.setText(view.getContext().getString(R.string.update_check_interval_summary, "240"));
                                break;
                        }
                    }).setOnDismissListener(dialogInterface -> {
                    }).show();
                    break;
                case 3:
                    new AsyncTasks() {
                        @Override
                        public void onPreExecute() {
                            mName.setVisibility(View.GONE);
                            mSummary.setVisibility(View.GONE);
                            mProgress.setVisibility(View.VISIBLE);
                        }

                        @Override
                        public void doInBackground() {
                            PackageData.acquireRepoData(view.getContext());
                        }

                        @Override
                        public void onPostExecute() {
                            if (Common.getJSONObject() != null) {
                                Utils.saveLong("ucTimeStamp", System.currentTimeMillis(), view.getContext());
                                mSummary.setText(view.getContext().getString(R.string.refresh_repo_summary, Common.getAdjustedDate(Utils.getLong("ucTimeStamp", 0, view.getContext()))));
                                mProgress.setVisibility(View.GONE);
                                mName.setVisibility(View.VISIBLE);
                                mSummary.setVisibility(View.VISIBLE);
                            }
                        }
                    }.execute();
                    break;
                case 4:
                    Utils.launchURL("https://gitlab.com/sunilpaulmathew/izzyondroid", (Activity) view.getContext());
                    break;
                case 5:
                    Utils.launchURL("https://www.paypal.me/menacherry", (Activity) view.getContext());
                    break;
            }
        }
    }

}