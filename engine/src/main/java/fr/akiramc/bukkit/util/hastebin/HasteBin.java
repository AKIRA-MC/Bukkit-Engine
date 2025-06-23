package fr.akiramc.bukkit.util.hastebin;

import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class HasteBin {
    public static String ENDPOINT = "https://paste.akiramc.net/";

    private static String parseAndGet(String s) {
        return new JsonParser().parse(s).getAsJsonObject().get(ENDPOINT).getAsString();
    }

    public static String paste(String s) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(ENDPOINT + "documents"))
                .POST(HttpRequest.BodyPublishers.ofString(s))
                .setHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                        "(KHTML, like Gecko) Chrome/59.0.3071.109 Safari/537.36")
                .timeout(Duration.ofSeconds(5))
                .build();

        try {
            HttpResponse<String> response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

            return ENDPOINT + "raw/" + new JsonParser().parse(response.body()).getAsJsonObject().get("key").getAsString();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            throw e;
        }
    }
}