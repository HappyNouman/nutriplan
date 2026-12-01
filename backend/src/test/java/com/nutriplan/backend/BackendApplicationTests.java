package com.nutriplan.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")  // use the in-memory test database, not the real MySQL
class BackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
