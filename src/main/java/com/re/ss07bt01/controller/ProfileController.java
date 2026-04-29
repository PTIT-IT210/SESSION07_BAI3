package com.re.ss07bt01.controller;

import com.re.ss07bt01.model.RestaurantProfile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
public class ProfileController {

    @GetMapping("/form")
    public String getProfile(Model model) {
        model.addAttribute("profile", new RestaurantProfile());
        return "profile";
    }

    @PostMapping("/merchant/update-profile")
    public String updateProfile(RestaurantProfile profile) {
        System.out.println("Ten quan: " + profile.getName());
        return "success";
    }

}
