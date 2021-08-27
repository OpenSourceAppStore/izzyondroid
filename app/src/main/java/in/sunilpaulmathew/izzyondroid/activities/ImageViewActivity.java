package in.sunilpaulmathew.izzyondroid.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageView;

import com.squareup.picasso.Picasso;

import in.sunilpaulmathew.izzyondroid.R;

/*
 * Created by sunilpaulmathew <sunil.kde@gmail.com> on August 19, 2021
 */
public class ImageViewActivity extends AppCompatActivity {

    public static final String mURL = "url";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_imageview);

        AppCompatImageView mImage = findViewById(R.id.image);
        Picasso.get().load(getIntent().getStringExtra(mURL)).placeholder(R.mipmap.ic_launcher_foreground).into(mImage);
    }

}