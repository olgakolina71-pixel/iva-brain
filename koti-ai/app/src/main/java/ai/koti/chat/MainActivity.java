package ai.koti.chat;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private WebView web;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        web.addJavascriptInterface(new PublicSources(), "KotiNative");
        web.setWebViewClient(new WebViewClient());
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }

    private String get(String address) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(address).openConnection();
        c.setRequestProperty("User-Agent", "KotiAI-Android/0.2 (public-page-reader)");
        c.setConnectTimeout(12000);
        c.setReadTimeout(15000);
        c.setInstanceFollowRedirects(true);
        try {
            int code = c.getResponseCode();
            if (code < 200 || code >= 300) throw new Exception("HTTP " + code);
            BufferedReader r = new BufferedReader(new InputStreamReader(c.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder b = new StringBuilder(); String line;
            while ((line = r.readLine()) != null && b.length() < 500000) b.append(line).append('\n');
            r.close(); return b.toString();
        } finally { c.disconnect(); }
    }

    private String clean(String s) {
        return s.replaceAll("(?is)<script.*?</script>", " ")
                .replaceAll("(?is)<style.*?</style>", " ")
                .replaceAll("<[^>]+>", " ")
                .replace("&amp;", "&").replace("&quot;", "\"")
                .replace("&#39;", "'").replace("&lt;", "<").replace("&gt;", ">")
                .replaceAll("\\s+", " ").trim();
    }

    private void callback(String name, String json) {
        if (!name.matches("[A-Za-z_$][A-Za-z0-9_$]*")) return;
        runOnUiThread(() -> web.evaluateJavascript("window." + name + "(" + json + ")", null));
    }

    private class PublicSources {
        @JavascriptInterface public void searchWeb(String query, String callbackName) {
            worker.execute(() -> {
                JSONArray out = new JSONArray();
                try {
                    String html = get("https://html.duckduckgo.com/html/?q=" + URLEncoder.encode(query, "UTF-8"));
                    Pattern p = Pattern.compile("(?is)<a[^>]*class=\"result__a\"[^>]*href=\"([^\"]+)\"[^>]*>(.*?)</a>");
                    Matcher m = p.matcher(html);
                    while (m.find() && out.length() < 6) {
                        String href = m.group(1).replace("&amp;", "&");
                        if (href.contains("uddg=")) {
                            try { href = java.net.URLDecoder.decode(href.substring(href.indexOf("uddg=") + 5).split("&")[0], "UTF-8"); } catch (Exception ignored) {}
                        }
                        JSONObject item = new JSONObject();
                        item.put("title", clean(m.group(2)));
                        item.put("url", href);
                        item.put("snippet", "");
                        out.put(item);
                    }
                    callback(callbackName, out.toString());
                } catch (Exception e) {
                    JSONObject err = new JSONObject();
                    try { err.put("error", "Публичный поиск временно недоступен: " + e.getMessage()); }
                    catch (Exception ignored) {}
                    callback(callbackName, err.toString());
                }
            });
        }

        @JavascriptInterface public void readGitHubFile(String repoPath, String callbackName) {
            worker.execute(() -> {
                JSONObject result = new JSONObject();
                try {
                    String[] parts = repoPath.trim().split("/");
                    if (parts.length < 3 || !parts[0].matches("[A-Za-z0-9_.-]+") || !parts[1].matches("[A-Za-z0-9_.-]+"))
                        throw new Exception("Укажи owner/repo/путь/к/файлу");
                    String owner = parts[0], repo = parts[1];
                    StringBuilder path = new StringBuilder();
                    for (int i = 2; i < parts.length; i++) {
                        if (parts[i].equals("..") || parts[i].contains(":")) throw new Exception("Некорректный путь");
                        if (path.length() > 0) path.append('/');
                        path.append(parts[i]);
                    }
                    String encodedPath = path.toString().replace(" ", "%20");
                    String raw;
                    try { raw = get("https://raw.githubusercontent.com/" + owner + "/" + repo + "/refs/heads/main/" + encodedPath); }
                    catch (Exception first) { raw = get("https://raw.githubusercontent.com/" + owner + "/" + repo + "/refs/heads/master/" + encodedPath); }
                    result.put("repo", owner + "/" + repo);
                    result.put("path", path.toString());
                    result.put("content", raw.length() > 30000 ? raw.substring(0, 30000) + "\n…[обрезано]" : raw);
                    result.put("readOnly", true);
                } catch (Exception e) {
                    try { result.put("error", "Не удалось прочитать публичный файл: " + e.getMessage()); } catch (Exception ignored) {}
                }
                callback(callbackName, result.toString());
            });
        }
    }

    @Override protected void onDestroy() {
        worker.shutdownNow();
        if (web != null) web.destroy();
        super.onDestroy();
    }
}