package org.example.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.client.HttpJsonClient;
import org.example.models.MeteoPoint;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class MeteoService {

    private final ObjectMapper mapper = new ObjectMapper();

    private static final DateTimeFormatter INFOCLIMAT_KEY_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Mets tes vraies valeurs ici
    private static final String INFOCLIMAT_AUTH =
            "";
    private static final String INFOCLIMAT_C =
            "712a2295cedfe3aa58f766095cc2c123";

    public List<MeteoPoint> getMeteo(String city) {
        try {
            // on recupere latitude et longitude de la ville
            String encodedCity = URLEncoder.encode(city, StandardCharsets.UTF_8);
            String geoUrl = "https://geocoding-api.open-meteo.com/v1/search?name=" + encodedCity;

            String geoJsonStr = HttpJsonClient.get(geoUrl);
            if(geoJsonStr.isEmpty()) {
                return Collections.emptyList();
            }
            JsonNode geoJson = mapper.readTree(geoJsonStr);

            JsonNode results = geoJson.path("results");
            if (!results.isArray() || results.isEmpty()) {
                return Collections.emptyList();
            }

            JsonNode first = results.get(0);
            double lat = first.path("latitude").asDouble();
            double lon = first.path("longitude").asDouble();

            // On construit l'URL de l'API avec la latitude et la longitude de la ville qu'on a récupérées.
            String infoUrl = "https://www.infoclimat.fr/public-api/gfs/json"
                    + "?_ll=" + lat + "," + lon
                    + "&_auth=U0kAF1EvVHZVeFNkDngKI1U9UmcIflVyB3sFZlo%2FB3oGbVQ1BGRdO18xVyoCLVZgAi8PbA02CDgLYAV9DnxQMVM5AGxROlQzVTpTNg4hCiFVe1IzCChVcgdlBWRaPgd6BmRUNQRnXSFfMVc8AjRWfAI2D2sNLQgvC2kFZQ5kUDNTOABtUTtUN1U8UzEOIQohVWBSOwg%2FVTkHNwVkWmMHbAZsVDgENF1tXzBXNAIsVmICMA9vDTUIOQtuBWIOYVAsUy8AHVFBVCtVelNzDmsKeFV7UmcIaVU5&_c=712a2295cedfe3aa58f766095cc2c123";

            String infoJsonStr = HttpJsonClient.get(infoUrl);
            JsonNode infoJson = mapper.readTree(infoJsonStr);

            // Convertir en liste {date, temperature, humidite}
            List<MeteoPoint> out = new ArrayList<>();

            Iterator<String> keys = infoJson.fieldNames();
            while (keys.hasNext()) {
                String key = keys.next();
                if (!looksLikeDateTimeKey(key)) continue;

                JsonNode bloc = infoJson.get(key);
                if (bloc == null || bloc.isNull()) continue;

                JsonNode t2m = bloc.path("temperature").path("2m");
                JsonNode h2m = bloc.path("humidite").path("2m");

                if (!t2m.isNumber() || !h2m.isNumber()) continue;

                double tempC = t2m.asDouble() - 273.15; // Kelvin -> Celsius
                double hum = h2m.asDouble();

                LocalDateTime date = LocalDateTime.parse(key, INFOCLIMAT_KEY_FORMAT);

                out.add(new MeteoPoint(date, round1(tempC), round1(hum)));
            }

            out.sort(Comparator.comparing(MeteoPoint::date));
            return out;

        } catch (Exception e) {
            throw new RuntimeException("Erreur MeteoService.getMeteo()", e);
        }
    }

    private boolean looksLikeDateTimeKey(String key) {
        return key.length() == 19 && key.charAt(4) == '-' && key.charAt(7) == '-' && key.charAt(10) == ' ';
    }

    private double round1(double v) {
        return Math.round(v * 10.0) / 10.0;
    }
}
