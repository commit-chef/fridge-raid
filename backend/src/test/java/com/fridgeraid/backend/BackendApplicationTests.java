package com.fridgeraid.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

// TODO: Docker 준비되면 @Import(TestcontainersConfiguration.class)로 되돌리기
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class FridgeRaidBackendApplicationTests {

	@Test
	void contextLoads() {}
}
