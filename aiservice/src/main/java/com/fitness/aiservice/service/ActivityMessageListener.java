package com.fitness.aiservice.service;

import com.fitness.aiservice.model.Activity;
import com.fitness.aiservice.model.Recommendation;
import com.fitness.aiservice.repo.RecommendationRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ActivityMessageListener {
    private final ActivityAiService aiService;
    private final RecommendationRepo recommendationRepo;

    @RabbitListener(queues="activity")
    public void processActivity(Activity activity){
        log.info("Riceived activity for processing: {}",activity.getId());
//        log.info("Generated Recommendation: {}",aiService.generateRecomandation(activity));
        Recommendation recommendation = aiService.generateRecomandation(activity);
        recommendationRepo.save(recommendation);
    }
}
