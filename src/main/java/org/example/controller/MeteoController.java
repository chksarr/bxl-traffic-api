package org.example.controller;

import org.example.models.MeteoPoint;
import org.example.service.MeteoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/weather")
public class MeteoController {
    private final MeteoService meteoService;
    private static final Logger log = LoggerFactory.getLogger(MeteoController.class);


    public MeteoController(MeteoService meteoService) {
        this.meteoService = meteoService;
    }

    @GetMapping("/city/{city}")
    public String get(@PathVariable("city") String city) {

        List<MeteoPoint> meteoPointList = meteoService.getMeteo(city);

        if (meteoPointList.isEmpty()) {
            return "Ville introuvable";
        }

        StringBuilder sb = new StringBuilder();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        for (MeteoPoint p : meteoPointList) {
            String line = p.date().format(fmt)
                    + " | " + p.temperatureC() + "°C"
                    + " | " + p.humidite() + "%";
            sb.append(line).append("\n");
        }
        return "<pre>" + sb.toString() + "</pre>";
    }
    // http://localhost:8080/api/weather/city/marseille
}