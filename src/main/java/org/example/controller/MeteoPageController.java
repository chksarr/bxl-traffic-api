package org.example.controller;

import org.example.models.MeteoPoint;
import org.example.service.AuthenticationService;
import org.example.service.MeteoService;
import org.example.session.UserSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@Controller
public class MeteoPageController {

    private final MeteoService meteoService;

    @Autowired
    public UserSession userSession;

    public MeteoPageController(MeteoService meteoService) {
        this.meteoService = meteoService;
    }

    @GetMapping("/weather/city/")
    public String page(@RequestParam(required = false) String city, Model model) {
        model.addAttribute("city", city);
        model.addAttribute("points", null);


        if (!userSession.isLoggedIn()) {
            return "redirect:/login";
        }

        return "meteos";
    }



    @GetMapping("/weather/city/{city}")
    public String pageCity(@PathVariable("city") String city, Model model) {

        if (!userSession.isLoggedIn()) {
            return "redirect:/login";
        }

        model.addAttribute("city", city);

        List<MeteoPoint> points = null;

        if (city != null && !city.isBlank()) {
            points = meteoService.getMeteo(city);
        }

        model.addAttribute("points", points);

        return "meteos"; // templates/meteos.html
    }
}
