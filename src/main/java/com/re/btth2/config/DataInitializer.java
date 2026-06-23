package com.re.btth2.config;

import com.re.btth2.entity.Account;
import com.re.btth2.entity.Artwork;
import com.re.btth2.entity.Role;
import com.re.btth2.repository.AccountRepository;
import com.re.btth2.repository.ArtworkRepository;
import com.re.btth2.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final AccountRepository accountRepository;
    private final ArtworkRepository artworkRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleRepository roleRepository,
                           AccountRepository accountRepository,
                           ArtworkRepository artworkRepository,
                           PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.accountRepository = accountRepository;
        this.artworkRepository = artworkRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Role adminRole = new Role();
        adminRole.setRoleName("ROLE_ADMIN");
        roleRepository.save(adminRole);

        Role artistRole = new Role();
        artistRole.setRoleName("ROLE_ARTIST");
        roleRepository.save(artistRole);

        Account admin = new Account();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setIsActive(true);
        admin.setRoles(Set.of(adminRole));
        accountRepository.save(admin);

        Account artist1 = new Account();
        artist1.setUsername("artist1");
        artist1.setPassword(passwordEncoder.encode("artist123"));
        artist1.setIsActive(true);
        artist1.setRoles(Set.of(artistRole));
        accountRepository.save(artist1);

        Account artist2 = new Account();
        artist2.setUsername("artist2");
        artist2.setPassword(passwordEncoder.encode("artist123"));
        artist2.setIsActive(true);
        artist2.setRoles(Set.of(artistRole));
        accountRepository.save(artist2);

        Artwork a1 = new Artwork();
        a1.setTitle("Sunset Landscape");
        a1.setDescription("A beautiful sunset painting");
        a1.setIsPublished(true);
        a1.setOwner(artist1);
        artworkRepository.save(a1);

        Artwork a2 = new Artwork();
        a2.setTitle("Abstract Dream");
        a2.setDescription("An abstract piece");
        a2.setIsPublished(false);
        a2.setOwner(artist1);
        artworkRepository.save(a2);

        Artwork a3 = new Artwork();
        a3.setTitle("Ocean Waves");
        a3.setDescription("Waves crashing on shore");
        a3.setIsPublished(true);
        a3.setOwner(artist2);
        artworkRepository.save(a3);

        Artwork a4 = new Artwork();
        a4.setTitle("Hidden Sketch");
        a4.setDescription("A draft sketch");
        a4.setIsPublished(false);
        a4.setOwner(artist2);
        artworkRepository.save(a4);
    }
}
