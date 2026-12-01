package com.panalsuite.userservice.config;

import com.panalsuite.userservice.model.AppUser;
import com.panalsuite.userservice.model.Role;
import com.panalsuite.userservice.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/** Loads the demo users the first time the service starts (only if the table is empty). */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final String DEMO_PASSWORD = "Demo1234";

    private final UserRepository userRepository;

    public DataSeeder(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        userRepository.saveAll(List.of(
                new AppUser("solicitante@panalsuite.test", "Camila Rojas", Role.REQUESTER, DEMO_PASSWORD),
                new AppUser("resolutor@panalsuite.test", "Diego Fuentes", Role.RESOLVER, DEMO_PASSWORD),
                new AppUser("resolutor2@panalsuite.test", "Valentina Soto", Role.RESOLVER, DEMO_PASSWORD),
                new AppUser("supervisor@panalsuite.test", "Andrea Muñoz", Role.SUPERVISOR, DEMO_PASSWORD)
        ));
    }
}
