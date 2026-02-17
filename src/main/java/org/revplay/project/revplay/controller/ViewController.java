package org.revplay.project.revplay.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * View Controller for serving HTML pages
 */
@Controller
public class ViewController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @GetMapping("/browse")
    public String browse() {
        return "browse";
    }

    @GetMapping("/search")
    public String search() {
        return "search";
    }

    @GetMapping("/playlists")
    public String playlists() {
        return "playlists";
    }

    @GetMapping("/favorites")
    public String favorites() {
        return "favorites";
    }

    @GetMapping("/history")
    public String history() {
        return "history";
    }

    @GetMapping("/artist/dashboard")
    public String artistDashboard() {
        return "artist-dashboard";
    }

    @GetMapping("/artist/upload")
    public String artistUpload() {
        return "artist-upload";
    }

    @GetMapping("/artist/albums")
    public String artistAlbums() {
        return "artist-albums";
    }

    @GetMapping("/playlists/{id}")
    public String playlistDetails(@PathVariable Long id, Model model) {
        model.addAttribute("playlistId", id);
        return "playlist-details";
    }
}
