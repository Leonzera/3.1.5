package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@SpringBootApplication
public class DemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);

        RestTemplate restTemplate = new RestTemplate();
        String url = "http://94.198.50.185:7081/api/users";


        ResponseEntity<String> getResponse = restTemplate.getForEntity(url, String.class);
        List<String> cookies = getResponse.getHeaders().get(HttpHeaders.SET_COOKIE);
        String sessionId = "";
        for (String cookie : cookies) {
            if (cookie.startsWith("JSESSIONID=")) {
                sessionId = cookies.get(0).split(";")[0];
                break;
            }
        }
        if (sessionId.isEmpty()) {
            throw new RuntimeException("Сессия не найдена в заголовках!");
        }


        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add(HttpHeaders.COOKIE, sessionId);


        User newUser = new User(3, "James", "Brown", 25);
        HttpEntity<User> postEntity = new HttpEntity<>(newUser, headers);
        ResponseEntity<String> postResponse = restTemplate.exchange(url, HttpMethod.POST, postEntity, String.class);
        String part1 = postResponse.getBody();


        newUser.setName("Thomas");
        newUser.setLastName("Shelby");
        HttpEntity<User> putEntity = new HttpEntity<>(newUser, headers);
        ResponseEntity<String> putResponse = restTemplate.exchange(url, HttpMethod.PUT, putEntity, String.class);
        String part2 = putResponse.getBody();


        HttpEntity<Void> deleteEntity = new HttpEntity<>(headers);
        ResponseEntity<String> deleteResponse = restTemplate.exchange(url + "/3", HttpMethod.DELETE, deleteEntity, String.class);
        String part3 = deleteResponse.getBody();


        String allParts = part1 + part2 + part3;
        System.out.println(allParts);
    }
}
