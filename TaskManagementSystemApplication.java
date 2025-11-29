package Task;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.r2dbc.R2dbcAutoConfiguration; // Імпортуйте цей клас

@SpringBootApplication(exclude = {R2dbcAutoConfiguration.class}) // Виключаємо реактивну конфігурацію
public class TaskManagementSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(TaskManagementSystemApplication.class, args);
    }
}