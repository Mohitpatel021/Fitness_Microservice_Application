package com.fitness.aiservice.services;

import com.fitness.aiservice.model.Activity;
import com.fitness.aiservice.model.Recommendation;
import com.fitness.aiservice.repository.RecommendationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ActivityMessageListener {

    private final RecommendationRepository recommendationRepository;

    private final ActivityAiService aiService;

    @RabbitListener(queues = "activity.queue")
    public void processActivity(Activity activity) {
        log.info("Received activity: {}", activity.getId());
        Recommendation recommendation = aiService.generateRecommendation(activity);
        log.info("Data Saved Successfully : {} ", recommendationRepository.save(recommendation));
    }
}
