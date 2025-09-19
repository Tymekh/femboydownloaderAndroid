package com.tyhnchan.femboydownloader;

import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONException;
import org.json.JSONObject;
import org.w3c.dom.Text;

import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    String TAG = "tyhmchan";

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

        ExecutorService executor = Executors.newSingleThreadExecutor();
        TextView textView = findViewById(R.id.text_view);

        executor.submit(() -> {
            try {
                Reddit reddit = new Reddit(); // fetch & parse in background
                ArrayList<JSONObject> tab = reddit.getImagePosts();

                // Build a string of URLs
                StringBuilder sb = new StringBuilder();
                for (JSONObject post : tab) {
                    sb.append(post.getString("url")).append("\n");
                }

                // Update TextView on main thread
                runOnUiThread(() -> textView.setText(sb.toString()));

            } catch (IOException | JSONException e) {
                Log.e(TAG, "Error fetching Reddit", e);
            }
        });


    }
}