package com.tyhnchan.femboydownloader;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;

public class Reddit {
    String TAG = "tyhmchan";
    List<String> redditList = List.of("femboy", "FemboyFashion", "femboymemes", "Femboy_Hispanos",
            "FemboyFitness", "teenfemboy", "femboy_thighs_", "fempark",
            "GothFemboy", "FemboyStyle", "StraightFemboys", "FemboyNation",
            "MildFemboys");
    String url;
    String selectedReddit;
    ArrayList<JSONObject> imagePosts = new ArrayList<>();
    Boolean ready = false;

    ExecutorService executorService = Executors.newSingleThreadExecutor();
    public Reddit() throws IOException, JSONException {

    }

    private ArrayList<JSONObject> getImagePosts(JSONObject jsonObject) throws JSONException {
        ArrayList<JSONObject> imagePosts = new ArrayList<>();

        JSONArray children = jsonObject.getJSONObject("data").getJSONArray("children");

        // Collect posts that have "url"
        for (int i = 0; i < children.length(); i++) {
            JSONObject postData = children.getJSONObject(i).getJSONObject("data");

            if (postData.has("url")) {
                String imageUrl = postData.getString("url");
                if (imageUrl.endsWith("jpg") || imageUrl.endsWith("png") || imageUrl.endsWith("jpeg")) {
                    Log.i(TAG, "Reddit: " + imageUrl);
                    imagePosts.add(postData);
                }
            }
        }
        return imagePosts;
    }

    public ArrayList<JSONObject> getImagePosts() {
        if(ready){
            return imagePosts;
        }
        return null;
    }

    public JSONObject getRandomImagePost() throws JSONException {
        setRandomReddit();
        url = getRedditUrl(selectedReddit);

        JSONObject jsonObject = fetchUrl(url);

        imagePosts = getImagePosts(jsonObject);

        if(ready){
            int random = new Random().nextInt(imagePosts.size()-1);
            return imagePosts.get(random);
        }
        return null;
    }

    public String  getRedditUrl(String reddit){
        return "https://www.reddit.com/r/"+ reddit +"/hot.json?limit=50";
    }

    public void setRandomReddit(){
        int random = new Random().nextInt(redditList.size()-1);
        selectedReddit = redditList.get(random);
    }

    private JSONObject fetchUrl(String url) throws JSONException {
        ready = false;
        CompletableFuture<String > future = CompletableFuture.supplyAsync(() -> {
            try {
                return  new FetchCallable(url).call();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });

        AtomicReference<String> jsonString = new AtomicReference<>();

        future.thenAccept(result -> {
            jsonString.set(result);
//            Log.i(TAG, "Reddit: future" + result);
        }).exceptionally(ex -> {
            return null;
        }).thenRun(() -> {
            executorService.shutdown();
            ready = true;
            Log.i(TAG, "future closed");
        });

        future.join();
        return new JSONObject(jsonString.get());
    }

    public String getSelectedReddit() {
        return selectedReddit;
    }
}


class FetchCallable implements Callable<String >{

    String TAG = "tyhmchan";
    private URL url;

    public FetchCallable(String url) throws MalformedURLException {
        this.url = new URL(url);
    }

    @Override
    public String call() throws Exception {
        String answer = "";
        try{
            HttpURLConnection urlConnection = (HttpURLConnection) url.openConnection();
            try {
                InputStream in = new BufferedInputStream(urlConnection.getInputStream());
                answer = readAll(in);
                Log.d(TAG, "fetchJson: "+answer);
                Log.i(TAG, "lenght: "+answer.length());
            }finally {
                urlConnection.disconnect();
            }

        }catch (Exception e){
            Log.e(TAG, "run: error fetching data", e);
        }
        return answer;
    }

    private String readAll(InputStream in) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(in));
        StringBuilder result = new StringBuilder();
        String line;
        while((line = reader.readLine()) != null){
            result.append(line);
        }
        return result.toString();
    }
}
