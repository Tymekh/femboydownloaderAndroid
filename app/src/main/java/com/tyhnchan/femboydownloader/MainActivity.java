package com.tyhnchan.femboydownloader;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.squareup.picasso.Picasso;

import org.json.JSONException;
import org.json.JSONObject;
import org.w3c.dom.Text;

import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.security.auth.login.LoginException;

public class MainActivity extends AppCompatActivity {

    String TAG = "tyhmchan";
    TextView currentReddit;
    TextView link;
    ImageView imageView;
    Button button;
    Reddit reddit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        currentReddit = findViewById(R.id.current_reddit);
        imageView = findViewById(R.id.image_view);
        button = findViewById(R.id.button);
        link = findViewById(R.id.link);

        try {
            reddit = new Reddit();
        } catch (IOException | JSONException | InterruptedException e) {
            throw new RuntimeException(e);
        }

        button.setOnClickListener((view) -> {
            runOnUiThread(() -> {
                Log.i(TAG, "Clicked 'Get'");
                try{
                    reddit.setRandomReddit();
                    Post object = reddit.getPost();
                    Log.i(TAG, "Reddit: "+object.getUrl());
                    Picasso.get()
                            .load(object.getUrl())
                            .into(imageView);
                    currentReddit.setText(reddit.getSelectedReddit());
                    link.setText(object.getUrl());

                } catch (Exception e) {
                    Log.e(TAG, "Clicked - Error ", e);
                }
            });
        });

    }
}