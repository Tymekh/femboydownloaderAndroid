package com.tyhnchan.femboydownloader;

import android.util.Log;

import com.squareup.picasso.Picasso;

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
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Random;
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

    HashMap<String, JSONObject> loadedJsons = new HashMap<>();
    String url;
    String selectedReddit;
    ArrayList<Post> imagePosts = new ArrayList<>();
    ExecutorService executorService = Executors.newSingleThreadExecutor();
    int preloadLimit = 1;
    Queue<Post> preload = new LinkedList<>();

    public Reddit() throws IOException, JSONException, InterruptedException {
        fillPreload();
    }

    public Post getPost() throws JSONException, InterruptedException {
        if(!preload.isEmpty()){
            Log.i(TAG, "Preload");
            Post tmp = preload.poll();
            fillPreload();
           return tmp;
        }else{
            return getRandomImagePost();
        }
    }

    private ArrayList<Post> getImagePostList(JSONObject jsonObject) throws JSONException {
        ArrayList<Post> imagePosts = new ArrayList<>();

        JSONArray children = jsonObject.getJSONObject("data").getJSONArray("children");

        // Collect posts that have "url"
        for (int i = 0; i < children.length(); i++) {
            JSONObject postData = children.getJSONObject(i).getJSONObject("data");

            if (postData.has("url")) {
                String imageUrl = postData.getString("url");
                if (imageUrl.endsWith("jpg") || imageUrl.endsWith("png") || imageUrl.endsWith("jpeg")) {
//                    Log.i(TAG, "Reddit: " + imageUrl);
                    imagePosts.add(new Post(postData));
                }
            }
        }
        return imagePosts;
    }

    public Post getRandomImagePost() throws JSONException, InterruptedException {
        setRandomReddit();
        url = getRedditLink(selectedReddit);

        JSONObject jsonObject = fetchUrl(url);

        while(jsonObject == null){
            wait(1);
        }

        imagePosts = getImagePostList(jsonObject);


        int random = new Random().nextInt(imagePosts.size() - 1);
        return imagePosts.get(random);
    }

    public String getRedditLink(String reddit){
        return "https://www.reddit.com/r/"+ reddit +"/hot.json?limit=50";
    }

    public void setRandomReddit(){
        int random = new Random().nextInt(redditList.size()-1);
        selectedReddit = redditList.get(random);
    }

    private JSONObject fetchUrl(String url) throws JSONException {
        if(loadedJsons.containsKey(url)){
            Log.i(TAG, "Json already fetched");
            return loadedJsons.get(url);
        }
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
            Log.i(TAG, "future closed");
        });

        future.join();
        if(jsonString.get() == null){
            Log.i(TAG, "error");
        }
        JSONObject jsonObject = new JSONObject(jsonString.get());
        loadedJsons.put(url, jsonObject);
        return jsonObject;
    }

    private void fillPreload() throws JSONException, InterruptedException {
        while(preload.size() < preloadLimit){
            Post post = getRandomImagePost();
            Picasso.get()
                    .load(post.getUrl())
                    .fetch();
            preload.add(post);
        }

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
//                Log.i(TAG, "lenght: "+answer.length());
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

class Post {
    String TAG = "tyhmchan";
    String url;
    String desc;
    String author;
    String title;
    String reddit;

    public Post(JSONObject obj) throws JSONException {
        this.title = obj.getString("title");
        this.desc = obj.getString("selftext");
        this.url = obj.getString("url");
        this.author = obj.getString("author");
        this.reddit = obj.getString("subreddit");
    }

    public String getUrl() {
        return url;
    }

    public String getDesc() {
        return desc;
    }

    public String getAuthor() {
        return author;
    }

    public String getTitle() {
        return title;
    }

    public String getReddit() {
        return reddit;
    }
}

