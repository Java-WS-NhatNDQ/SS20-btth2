package com.re.btth2.service;

import com.re.btth2.dto.ArtworkDTO;
import com.re.btth2.entity.Account;
import com.re.btth2.entity.Artwork;
import com.re.btth2.repository.AccountRepository;
import com.re.btth2.repository.ArtworkRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ArtworkService {

    private final ArtworkRepository artworkRepository;
    private final AccountRepository accountRepository;

    public ArtworkService(ArtworkRepository artworkRepository, AccountRepository accountRepository) {
        this.artworkRepository = artworkRepository;
        this.accountRepository = accountRepository;
    }

    public List<ArtworkDTO> getArtworks() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        Account currentAccount = accountRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        List<Artwork> allArtworks = artworkRepository.findAll();

        List<Artwork> filteredArtworks = allArtworks.stream()
                .filter(artwork -> {
                    if (roles.contains("ROLE_ADMIN")) {
                        return true;
                    }
                    if (roles.contains("ROLE_ARTIST")) {
                        boolean isPublic = artwork.getIsPublished() != null && artwork.getIsPublished();
                        boolean isOwner = artwork.getOwner() != null
                                && artwork.getOwner().getId().equals(currentAccount.getId());
                        return isPublic || isOwner;
                    }
                    return false;
                })
                .collect(Collectors.toList());

        return filteredArtworks.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private ArtworkDTO convertToDTO(Artwork artwork) {
        ArtworkDTO dto = new ArtworkDTO();
        dto.setId(artwork.getId());
        dto.setTitle(artwork.getTitle());
        dto.setDescription(artwork.getDescription());
        dto.setIsPublished(artwork.getIsPublished());
        dto.setOwnerName(artwork.getOwner() != null ? artwork.getOwner().getUsername() : null);
        return dto;
    }
}
