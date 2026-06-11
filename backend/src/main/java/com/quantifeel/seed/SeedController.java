package com.quantifeel.seed;

import com.quantifeel.seed.dto.SeedResult;
import org.springframework.context.annotation.Profile;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Dev-only utility to populate the database with realistic synthetic telemetry
 * for demos. {@link Profile @Profile("dev")} means the bean — and therefore the
 * route — simply doesn't exist outside the dev profile, so it can't be hit in
 * prod. It is also ADMIN-guarded, matching the destructive (wipe-and-regenerate)
 * nature of the operation.
 */
@RestController
@RequestMapping("/api/admin/seed")
@Profile("dev")
public class SeedController {

    private final SeedService service;

    public SeedController(SeedService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public SeedResult seed() {
        return service.generate();
    }
}
