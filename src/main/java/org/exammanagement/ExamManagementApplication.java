//package org.exammanagement;
//
//import org.springframework.boot.SpringApplication;
//import org.springframework.boot.autoconfigure.SpringBootApplication;
//
//@SpringBootApplication
//public class ExamManagementApplication {
//    public static void main(String[] args) {
//        SpringApplication.run(ExamManagementApplication.class, args);
//    }
//}
package org.exammanagement;

import org.exammanagement.model.Role;
import org.exammanagement.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ExamManagementApplication {
    public static void main(String[] args) {
        SpringApplication.run(ExamManagementApplication.class, args);
    }

    // Tạo role mặc định nếu chưa tồn tại
//    @Bean
//    public CommandLineRunner seedDefaultRole(RoleRepository roleRepository) {
//        return args -> {
//            if (!roleRepository.existsById("EMPLOYEE")) {
//                Role role = new Role();
//                role.setRoleId("EMPLOYEE");
//                role.setName("Nhân viên");
//                role.setDescription("Vai trò mặc định cho người dùng mới");
//                roleRepository.save(role);
//                System.out.println("✅ Đã tạo role EMPLOYEE mặc định.");
//            }
//        };
//    }
}
