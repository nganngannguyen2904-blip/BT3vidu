package vn.iotstar.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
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

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner initData(RoleRepository roles,
                               UserRepository users,
                               CategoryRepository categories,
                               ProductRepository products,
                               PasswordEncoder encoder,
                               @Value("${ADMIN_EMAIL:trungnh@hcmute.edu.vn}") String adminEmail,
                               @Value("${ADMIN_PASSWORD:123456}") String adminPassword) {
        return args -> {
            Role userRole = roles.findByNameIgnoreCase("USER").orElseGet(() -> roles.save(new Role("USER")));
            Role adminRole = roles.findByNameIgnoreCase("ADMIN").orElseGet(() -> roles.save(new Role("ADMIN")));

            User admin = users.findByEmailIgnoreCase(adminEmail).orElseGet(() -> {
                User u = new User();
                u.setEmail(adminEmail.toLowerCase());
                u.setFullName("System Administrator");
                u.setPassword(encoder.encode(adminPassword));
                u.setRole(adminRole);
                u.setEnabled(true);
                return users.save(u);
            });

            User normalUser = users.findByEmailIgnoreCase("user@hcmute.edu.vn").orElseGet(() -> {
                User u = new User();
                u.setEmail("user@hcmute.edu.vn");
                u.setFullName("Nguyễn Văn Demo");
                u.setPassword(encoder.encode("123456"));
                u.setRole(userRole);
                u.setEnabled(true);
                return users.save(u);
            });

            if (categories.count() == 0) {
                Category cPhone = categories.save(new Category("Điện thoại", "Smartphone 5G chính hãng"));
                Category cLaptop = categories.save(new Category("Laptop", "Laptop văn phòng & lập trình"));
                Category cWatch = categories.save(new Category("Đồng hồ thông minh", "Smartwatch thể thao & sức khỏe"));
                Category cAudio = categories.save(new Category("Âm thanh", "Tai nghe & loa Bluetooth"));

                if (products.count() == 0) {
                    Product p1 = new Product();
                    p1.setName("iPhone 16 Pro 128GB");
                    p1.setDescription("Chip A18 Pro, camera 48MP Fusion, màn hình ProMotion 120Hz.");
                    p1.setPrice(new BigDecimal("28990000"));
                    p1.setStock(20);
                    p1.setImageUrl("/images/prod-phone.png");
                    p1.setCategory(cPhone);
                    p1.setUser(admin);

                    Product p2 = new Product();
                    p2.setName("Xiaomi 15 Ultra");
                    p2.setDescription("Ống kính Leica, màn hình AMOLED LTPO 2K.");
                    p2.setPrice(new BigDecimal("23990000"));
                    p2.setStock(15);
                    p2.setImageUrl("/images/prod-phone.png");
                    p2.setCategory(cPhone);
                    p2.setUser(normalUser);

                    Product p3 = new Product();
                    p3.setName("MacBook Pro 14 M4");
                    p3.setDescription("RAM 16GB, SSD 512GB, màn hình Liquid Retina XDR.");
                    p3.setPrice(new BigDecimal("39990000"));
                    p3.setStock(8);
                    p3.setImageUrl("/images/prod-laptop.png");
                    p3.setCategory(cLaptop);
                    p3.setUser(admin);

                    Product p4 = new Product();
                    p4.setName("ThinkPad X1 Carbon Gen 12");
                    p4.setDescription("Siêu bền, bàn phím chuyên dụng cho lập trình viên.");
                    p4.setPrice(new BigDecimal("35490000"));
                    p4.setStock(6);
                    p4.setImageUrl("/images/prod-laptop.png");
                    p4.setCategory(cLaptop);
                    p4.setUser(normalUser);

                    Product p5 = new Product();
                    p5.setName("Samsung Galaxy Watch 7");
                    p5.setDescription("Cảm biến BioActive, GPS kép, màn hình Sapphire.");
                    p5.setPrice(new BigDecimal("7490000"));
                    p5.setStock(22);
                    p5.setImageUrl("/images/prod-watch.png");
                    p5.setCategory(cWatch);
                    p5.setUser(admin);

                    Product p6 = new Product();
                    p6.setName("Sony WH-1000XM5");
                    p6.setDescription("Chống ồn chủ động 8 micro, pin 30 giờ.");
                    p6.setPrice(new BigDecimal("6990000"));
                    p6.setStock(19);
                    p6.setImageUrl("/images/prod-audio.png");
                    p6.setCategory(cAudio);
                    p6.setUser(normalUser);

                    products.saveAll(List.of(p1, p2, p3, p4, p5, p6));
                }
            }
        };
    }
}
