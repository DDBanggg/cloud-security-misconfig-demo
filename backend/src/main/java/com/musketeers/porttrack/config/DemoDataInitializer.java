package com.musketeers.porttrack.config;

import com.musketeers.porttrack.entity.Portfolio;
import com.musketeers.porttrack.entity.Room;
import com.musketeers.porttrack.entity.User;
import com.musketeers.porttrack.entity.enums.RoomStatus;
import com.musketeers.porttrack.entity.enums.RoomType;
import com.musketeers.porttrack.entity.enums.UserRole;
import com.musketeers.porttrack.repository.PortfolioRepository;
import com.musketeers.porttrack.repository.RoomRepository;
import com.musketeers.porttrack.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DemoDataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final PortfolioRepository portfolioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${DEMO_LECTURER_USERNAME:lecturer_demo}")
    private String lecturerUsername;

    @Value("${DEMO_LECTURER_PASSWORD:Lecturer@123}")
    private String lecturerPassword;

    @Value("${DEMO_STUDENT_USERNAME:student_demo}")
    private String studentUsername;

    @Value("${DEMO_STUDENT_PASSWORD:Student@123}")
    private String studentPassword;

    @Override
    @Transactional
    public void run(String... args) {
        User lecturer = userRepository.findByUsername(lecturerUsername)
                .orElseGet(() -> userRepository.save(User.builder()
                        .username(lecturerUsername)
                        .passwordHash(passwordEncoder.encode(lecturerPassword))
                        .role(UserRole.LECTURER)
                        .build()));

        User student = userRepository.findByUsername(studentUsername)
                .orElseGet(() -> userRepository.save(User.builder()
                        .username(studentUsername)
                        .passwordHash(passwordEncoder.encode(studentPassword))
                        .role(UserRole.STUDENT)
                        .build()));

        Room room = roomRepository.findByCode("INVEST-2026")
                .orElseGet(() -> roomRepository.save(Room.builder()
                        .name("Investment Practice 2026")
                        .code("INVEST-2026")
                        .type(RoomType.PUBLIC)
                        .ownerId(lecturer.getId())
                        .initialBalance(new BigDecimal("100000000.00"))
                        .status(RoomStatus.RUNNING)
                        .startTime(LocalDateTime.now().minusDays(1))
                        .endTime(LocalDateTime.now().plusDays(30))
                        .build()));

        if (!portfolioRepository.existsByUserIdAndRoomId(student.getId(), room.getId())) {
            portfolioRepository.save(Portfolio.builder()
                    .user(student)
                    .room(room)
                    .cashBalance(room.getInitialBalance())
                    .submissionUrl("http://localhost:9000/porttrack-submissions/demo/student-portfolio-report.txt")
                    .submissionUpdatedAt(LocalDateTime.now())
                    .build());
        }
    }
}
