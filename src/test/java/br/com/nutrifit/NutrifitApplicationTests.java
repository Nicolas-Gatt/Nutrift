package br.com.nutrifit;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootTest
class NutrifitApplicationTests {

	@Test
	void contextLoads() {
		BCryptPasswordEncoder pe = new BCryptPasswordEncoder();
		String hash123456 = pe.encode("123456");
		System.out.println("==================================================");
		System.out.println("BCRYPT HASH FOR 123456: " + hash123456);
		System.out.println("==================================================");
	}

}




