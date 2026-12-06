package com.zabava.api.catalog;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

@Service
public class YggTorrentService {

    private static final String BASE = "https://www.yggtorrent.my";
    private static final Pattern DETAIL = Pattern.compile("/detail/\\d+");
    private static final Pattern TORRENT = Pattern.compile("/get_torrents/[A-Za-z0-9]+");

    private final HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();

    public String firstTorrentUrl(String title) {
        try {
            HttpRequest post = HttpRequest.newBuilder(URI.create(BASE + "/"))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString("torrentSearch=" + java.net.URLEncoder.encode(title, java.nio.charset.StandardCharsets.UTF_8)))
                    .build();
            HttpResponse<String> resp = client.send(post, HttpResponse.BodyHandlers.ofString());
            String body = resp.body();
            Matcher m = DETAIL.matcher(body);
            if (!m.find()) return null;
            String detailPath = m.group();
            HttpRequest get = HttpRequest.newBuilder(URI.create(BASE + detailPath)).GET().build();
            HttpResponse<String> d = client.send(get, HttpResponse.BodyHandlers.ofString());
            Matcher t = TORRENT.matcher(d.body());
            if (!t.find()) return null;
            return BASE + t.group();
        } catch (Exception e) {
            return null;
        }
    }
}