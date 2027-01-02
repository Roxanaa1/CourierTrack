package com.example.couriertrack.config;

import com.example.couriertrack.entity.Platform;
import com.example.couriertrack.repository.PlatformRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final PlatformRepository platformRepository;

    @Override
    @Transactional
    public void run(String... args) {

        List<String> platforms = List.of(
                "Wolt",
                "Glovo",
                "Bolt Food",
                "Other"
        );

        for (String name : platforms) {

            if (!platformRepository.existsByNameIgnoreCase(name)) {

                Platform platform = Platform.builder()
                        .name(name)
                        .active(true)
                        .build();

                platformRepository.save(platform);

                log.info("Platform initialized: {}", name);
            }
        }
    }
}