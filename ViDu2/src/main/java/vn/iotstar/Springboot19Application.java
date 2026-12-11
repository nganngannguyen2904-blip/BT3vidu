package vn.iotstar;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;

import java.math.BigDecimal;
import java.util.List;

@SpringBootApplication
public class Springboot19Application {

    public static void main(String[] args) {
        SpringApplication.run(Springboot19Application.class, args);
    }

    @Bean
    CommandLineRunner init(
            RoleRepository roleRepository,
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            Role userRole = roleRepository.findByName("ROLE_USER")
                    .orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_USER").build()));
            Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                    .orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_ADMIN").build()));

            User user01 = userRepository.findByUsername("user01")
                    .orElseGet(() -> userRepository.save(User.builder()
                            .username("user01")
                            .email("user01@gmail.com")
                            .password(passwordEncoder.encode("123456"))
                            .fullName("Nguyễn Hữu Trung")
                            .images("/images/user.png")
                            .role(userRole)
                            .enabled(true)
                            .build()));

            User admin = userRepository.findByUsername("admin")
                    .orElseGet(() -> userRepository.save(User.builder()
                            .username("admin")
                            .email("admin@uteshop.vn")
                            .password(passwordEncoder.encode("123456"))
                            .fullName("Quản trị viên UTEShop")
                            .images("/images/admin.png")
                            .role(adminRole)
                            .enabled(true)
                            .build()));

            if (categoryRepository.count() == 0) {
                Category cPhone = categoryRepository.save(Category.builder()
                        .name("Điện thoại")
                        .description("Smartphone chính hãng 5G, camera AI")
                        .build());
                Category cLaptop = categoryRepository.save(Category.builder()
                        .name("Laptop")
                        .description("Laptop học tập, văn phòng và đồ họa")
                        .build());
                Category cWatch = categoryRepository.save(Category.builder()
                        .name("Đồng hồ thông minh")
                        .description("Smartwatch theo dõi sức khỏe & thể thao")
                        .build());
                Category cAudio = categoryRepository.save(Category.builder()
                        .name("Âm thanh & Phụ kiện")
                        .description("Tai nghe không dây, loa Bluetooth")
                        .build());

                if (productRepository.count() == 0) {
                    productRepository.saveAll(List.of(
                            Product.builder()
                                    .name("iPhone 16 Pro Max 256GB")
                                    .description("Chip A18 Pro, màn hình Super Retina XDR 6.9 inch, khung titan.")
                                    .price(new BigDecimal("32990000"))
                                    .stock(18)
                                    .imageUrl("/images/prod-phone.png")
                                    .category(cPhone)
                                    .user(admin)
                                    .build(),
                            Product.builder()
                                    .name("Samsung Galaxy S25 Ultra")
                                    .description("Camera 200MP, S-Pen tích hợp, pin 5000mAh sạc nhanh 45W.")
                                    .price(new BigDecimal("29490000"))
                                    .stock(14)
                                    .imageUrl("/images/prod-phone.png")
                                    .category(cPhone)
                                    .user(user01)
                                    .build(),
                            Product.builder()
                                    .name("MacBook Air M3 13 inch")
                                    .description("RAM 16GB, SSD 512GB, thời lượng pin lên đến 18 giờ.")
                                    .price(new BigDecimal("27990000"))
                                    .stock(10)
                                    .imageUrl("/images/prod-laptop.png")
                                    .category(cLaptop)
                                    .user(admin)
                                    .build(),
                            Product.builder()
                                    .name("ASUS Zenbook 14 OLED")
                                    .description("Màn hình OLED 2.8K 120Hz, siêu mỏng nhẹ 1.2kg.")
                                    .price(new BigDecimal("22490000"))
                                    .stock(9)
                                    .imageUrl("/images/prod-laptop.png")
                                    .category(cLaptop)
                                    .user(user01)
                                    .build(),
                            Product.builder()
                                    .name("Apple Watch Series 10 GPS")
                                    .description("Theo dõi nhịp tim, giấc ngủ, chống nước 50m.")
                                    .price(new BigDecimal("10490000"))
                                    .stock(25)
                                    .imageUrl("/images/prod-watch.png")
                                    .category(cWatch)
                                    .user(user01)
                                    .build(),
                            Product.builder()
                                    .name("Tai nghe Sony WF-1000XM5")
                                    .description("Chống ồn chủ động hàng đầu, hỗ trợ LDAC Hi-Res Audio.")
                                    .price(new BigDecimal("5490000"))
                                    .stock(32)
                                    .imageUrl("/images/prod-audio.png")
                                    .category(cAudio)
                                    .user(admin)
                                    .build()
                    ));
                }
            }
        };
    }
}
