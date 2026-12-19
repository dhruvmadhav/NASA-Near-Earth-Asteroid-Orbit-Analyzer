import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;

public class NasaFetcher {
    private static final String API_KEY = "rWT9TNGFMJzMcgtJDCwb8FfhTpdRTknnDmpwKDPG";

    public static ArrayList<Asteroid> fetchAsteroids(String date) throws Exception {
        String cleanDate = date.replaceAll("\\s+", "");
        String cleanKey = API_KEY.replaceAll("\\s+", "");

        String url = "https://api.nasa.gov/neo/rest/v1/feed?start_date=" + cleanDate
                + "&end_date=" + cleanDate + "&api_key=" + cleanKey;

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("NASA API returned HTTP " + response.statusCode() + ": " + response.body());
        }

        return parseAsteroids(response.body());
    }

    private static ArrayList<Asteroid> parseAsteroids(String json) {
        ArrayList<Asteroid> list = new ArrayList<>();
        String[] blocks = json.split("\"neo_reference_id\":");

        for (int i = 1; i < blocks.length; i++) {
            String block = blocks[i];
            try {
                String name = extractString(block, "\"name\":\"", "\"");

                String metersBlock = extractString(block, "\"meters\":{", "}");
                String endChar = metersBlock.contains(",") ? "," : "}";
                double diameterMeters = Double.parseDouble(
                        extractString(metersBlock + "}", "\"estimated_diameter_max\":", endChar)
                );

                boolean hazardous = Boolean.parseBoolean(
                        extractString(block, "\"is_potentially_hazardous_asteroid\":", ",")
                );
                double velocityKmPerSec = Double.parseDouble(
                        extractString(block, "\"kilometers_per_second\":\"", "\"")
                );
                double lunarDist = Double.parseDouble(
                        extractString(block, "\"lunar\":\"", "\"")
                );

                list.add(new Asteroid(name, diameterMeters, velocityKmPerSec, lunarDist, hazardous));
            } catch (Exception ignored) {
                // Skip any incomplete entry
            }
        }
        return list;
    }

    private static String extractString(String text, String startMarker, String endMarker) {
        int start = text.indexOf(startMarker);
        if (start == -1) return "";
        start += startMarker.length();
        int end = text.indexOf(endMarker, start);
        if (end == -1) return "";
        return text.substring(start, end).trim();
    }
}