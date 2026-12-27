package ar.com.tienda.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PlanesController {

    @GetMapping("/planes")
    public String planes() {
        return "planes";
    }
}