package com.example.theProject.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.List;
import java.util.Map;

@Service
public class QuizService {

    private static final String OPEN_TRIVIA_API_URL = "https://opentdb.com/api.php";

    public List<Map<String, Object>> fetchQuizQuestions(String category, String difficulty, int amount) {
        String apiUrl = OPEN_TRIVIA_API_URL + "?amount=" + amount + "&category=" + category + "&difficulty=" + difficulty + "&type=multiple";
        RestTemplate restTemplate = new RestTemplate();
        Map<String, Object> response = restTemplate.getForObject(apiUrl, Map.class);
        return (List<Map<String, Object>>) response.get("results");
    }
}