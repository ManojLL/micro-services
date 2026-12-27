package com.manojll.inventory

import com.manojll.common.test.TestcontainersConfiguration
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import

@Import(TestcontainersConfiguration::class)
@SpringBootTest
class InventoryApplicationTests {

	@Test
	fun contextLoads() {
	}

}
