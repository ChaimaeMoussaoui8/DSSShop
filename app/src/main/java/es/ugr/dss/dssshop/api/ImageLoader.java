package es.ugr.dss.dssshop.api;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.view.View;
import android.widget.ImageView;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ImageLoader {

    private static final ExecutorService executor = Executors.newFixedThreadPool(3);
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());
    private static final LruCache<String, Bitmap> cache = new LruCache<>(20);

    private ImageLoader() {
    }

    public static String toAbsoluteUrl(String imageUrl) {
        if (imageUrl == null || imageUrl.isEmpty()) {
            return null;
        }
        if (imageUrl.startsWith("http://") || imageUrl.startsWith("https://")) {
            return imageUrl;
        }
        String path = imageUrl.startsWith("/") ? imageUrl.substring(1) : imageUrl;
        return ApiClient.BASE_URL + path;
    }

    public static void load(String imageUrl, ImageView target) {
        String url = toAbsoluteUrl(imageUrl);
        target.setTag(url);
        if (url == null) {
            target.setVisibility(View.GONE);
            return;
        }
        target.setVisibility(View.VISIBLE);

        Bitmap cached = cache.get(url);
        if (cached != null) {
            target.setImageBitmap(cached);
            return;
        }
        target.setImageDrawable(null);

        executor.execute(() -> {
            Bitmap bitmap = download(url);
            mainHandler.post(() -> {
                if (bitmap == null) {
                    if (url.equals(target.getTag())) {
                        target.setVisibility(View.GONE);
                    }
                    return;
                }
                cache.put(url, bitmap);
                if (url.equals(target.getTag())) {
                    target.setImageBitmap(bitmap);
                }
            });
        });
    }

    private static Bitmap download(String url) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            try (InputStream in = connection.getInputStream()) {
                return BitmapFactory.decodeStream(in);
            }
        } catch (Exception e) {
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}