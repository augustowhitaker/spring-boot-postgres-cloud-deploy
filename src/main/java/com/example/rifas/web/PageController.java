package com.example.rifas.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/airfryer")
    public String airfryer() {
        return "forward:/airfryer.html";
    }

    @GetMapping("/aquecedor")
    public String aquecedor() {
        return "redirect:/airfryer";
    }

    @GetMapping("/secador")
    public String secador() {
        return "forward:/secador.html";
    }

    @GetMapping("/admin")
    public String admin() {
        return "forward:/admin.html";
    }
}
