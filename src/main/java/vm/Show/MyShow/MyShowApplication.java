package vm.Show.MyShow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MyShowApplication {

	public static void main(String[] args) {
		SpringApplication.run(MyShowApplication.class, args);
	}

}
