package ru.pozdeev.starter;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import ru.pozdeev.starter.gradle.LoggingStarterAutoConfiguration;

@SpringBootTest
class LoggingStarterGradleApplicationTests {

	@Test
	void contextLoads() {
	}

	@Test
	void someTest() {
		LoggingStarterAutoConfiguration.println("string");
	}

}
