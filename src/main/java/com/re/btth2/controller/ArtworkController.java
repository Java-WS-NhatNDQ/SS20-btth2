package com.re.btth2.controller;

import com.re.btth2.dto.ApiResponse;
import com.re.btth2.dto.ArtworkDTO;
import com.re.btth2.service.ArtworkService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/gallery/artworks")
public class ArtworkController {

    private final ArtworkService artworkService;

    public ArtworkController(ArtworkService artworkService) {
        this.artworkService = artworkService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ArtworkDTO>>> getArtworks() {
        List<ArtworkDTO> artworks = artworkService.getArtworks();
        return ResponseEntity.ok(new ApiResponse<>("Artworks retrieved", artworks));
    }
}
