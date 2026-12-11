package vn.iotstar;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;
import vn.iotstar.entity.Product;
import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;
import vn.iotstar.repository.ProductRepository;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;

import java.math.BigDecimal;
import java.util.List;

@SpringBootApplication
public class ShopApplication {
    public static void main(String[] args) {
        SpringApplication.run(ShopApplication.class, args);
    }

    @Bean
    CommandLineRunner seedData(
            RoleRepository roleRepository,
            UserRepository userRepository,
            ProductRepository productRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            Role userRole = roleRepository.findByName("ROLE_USER")
                    .orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_USER").build()));
            Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                    .orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_ADMIN").build()));

            User admin = userRepository.findByUsername("admin")
                    .orElseGet(() -> userRepository.save(User.builder()
                            .username("admin")
                            .email("admin@iotstar.vn")
                            .password(passwordEncoder.encode("123456"))
                            .fullName("Administrator")
                            .enabled(true)
                            .role(adminRole)
                            .build()));

            User normalUser = userRepository.findByUsername("trungnh")
                    .orElseGet(() -> userRepository.save(User.builder()
                            .username("trungnh")
                            .email("trungnh@hcmute.edu.vn")
                            .password(passwordEncoder.encode("123456"))
                            .fullName("Nguyễn Hữu Trung")
                            .enabled(true)
                            .role(userRole)
                            .build()));

            if (productRepository.count() == 0) {
                productRepository.saveAll(List.of(
                        Product.builder()
                                .name("Điện thoại Oppo A95")
                                .description("Màn hình AMOLED 6.43 inch, RAM 8GB, pin 5000mAh sạc nhanh 33W.")
                                .price(new BigDecimal("6490000"))
                                .imageUrl("/images/prod-phone.png|demo-phone")
                                .user(normalUser)
                                .build(),
                        Product.builder()
                                .name("Laptop Dell XPS 13")
                                .description("Intel Core Ultra, 16GB RAM, SSD 512GB NVMe.")
                                .price(new BigDecimal("31990000"))
                                .imageUrl("/images/prod-laptop.png|demo-laptop")
                                .user(admin)
                                .build(),
                        Product.builder()
                                .name("Đồng hồ Garmin Forerunner")
                                .description("GPS đa băng tần, đo nhịp tim, pin 14 ngày.")
                                .price(new BigDecimal("8990000"))
                                .imageUrl("/images/prod-watch.png|demo-watch")
                                .user(normalUser)
                                .build(),
                        Product.builder()
                                .name("Tai nghe AirPods Pro 2")
                                .description("Chống ồn chủ động, cổng USB-C, Spatial Audio.")
                                .price(new BigDecimal("5790000"))
                                .imageUrl("/images/prod-audio.png|demo-audio")
                                .user(admin)
                                .build()
                ));
            }
        };
    }
}
