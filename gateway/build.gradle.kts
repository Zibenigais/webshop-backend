plugins {
	java
	id("org.springframework.boot")
	id("io.spring.dependency-management")
}

group = "fi.school.webshop"
version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(21)
	}
}

repositories {
	mavenCentral()
}

dependencyManagement {
	imports {
		// Spring Cloud 2025.1.x is the release train that matches Spring Boot 4.1 (2026.0 needs Boot 4.2).
		mavenBom("org.springframework.cloud:spring-cloud-dependencies:2025.1.5")
	}
}

dependencies {
	// No database, no JPA, no business logic: the gateway only routes.
	implementation("org.springframework.cloud:spring-cloud-starter-gateway-server-webflux")
}
