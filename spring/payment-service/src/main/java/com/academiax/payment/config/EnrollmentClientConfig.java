package com.academiax.payment.config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
@Configuration public class EnrollmentClientConfig {
 @Bean RestClient enrollmentClient(@Value("${ENROLLMENT_URL:http://localhost:8083}") String url){return RestClient.builder().baseUrl(url).build();}
}
