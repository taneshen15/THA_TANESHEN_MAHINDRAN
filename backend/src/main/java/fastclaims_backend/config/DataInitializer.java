package fastclaims_backend.config;

import fastclaims_backend.entity.Claimant;
import fastclaims_backend.entity.ClaimsOfficer;
import fastclaims_backend.repository.ClaimantRepository;
import fastclaims_backend.repository.ClaimsOfficerRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initializeData(
            ClaimantRepository claimantRepository,
            ClaimsOfficerRepository officerRepository) {

        return args -> {

            if (claimantRepository.count() == 0) {

                claimantRepository.saveAll(List.of(
                    new Claimant(
                        "Adam Tan",
                        "adam@example.com",
                        "Malaysia"
                    ),
                    new Claimant(
                        "Sarah Lim",
                        "sarah@example.com",
                        "Malaysia"
                    ),
                    new Claimant(
                        "Daniel Lee",
                        "daniel@example.com",
                        "Singapore"
                    )
                ));

                System.out.println(
                    "Sample claimants created."
                );
            }

            if (officerRepository.count() == 0) {

                officerRepository.saveAll(List.of(
                    new ClaimsOfficer(
                        "James Wong",
                        "james@example.com",
                        "Malaysia"
                    ),
                    new ClaimsOfficer(
                        "Priya Kumar",
                        "priya@example.com",
                        "Malaysia"
                    ),
                    new ClaimsOfficer(
                        "Michelle Chen",
                        "michelle@example.com",
                        "Singapore"
                    )
                ));

                System.out.println(
                    "Sample claims officers created."
                );
            }
        };
    }
}