package com.fitness.activityservice.service;

import com.fitness.activityservice.dto.ActivityRequest;
import com.fitness.activityservice.dto.ActivityResponse;
import com.fitness.activityservice.modal.Activity;
import com.fitness.activityservice.modal.Name;
import com.fitness.activityservice.repo.ActivityRepo;
import com.fitness.activityservice.repo.NameRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
@Slf4j
public class ActivityService {
    @Autowired
    private ActivityRepo activityRepo;
    @Autowired
    private NameRepo nameRepo;
    private final UserValidationService userValidationService;

    private final RabbitTemplate rabbitTemplate; // inbuilt Helper class that simplifies synchronous RabbitMq access

    @Value("${rabbitmq.exchange.name}") // getting these from yml file
    private String exchange;
    @Value("${rabbitmq.routing.key}")
    private String routingKey;

    public ActivityResponse trackActivity(ActivityRequest request) {
        boolean isValidUser = userValidationService.validateUser(request.getUserId());
        if(!isValidUser){
            throw new RuntimeException("Invalid User: "+ request.getUserId());
        }
        Activity activity = Activity.builder()
                .userId(request.getUserId())
                .type(request.getType())
                .duration(request.getDuration())
                .startTime(request.getStartTime())
                .caloriesBurned(request.getCaloriesBurned())
                .additionalMetrics(request.getAdditionalMetrics())
                .build();

            Activity savedActivity = activityRepo.save(activity);
//            Publishing  to RabbitMq for AI Processing
            try{
                    rabbitTemplate.convertAndSend(exchange,routingKey,savedActivity);
            } catch (Exception e) {
                log.error("Failed to publish Message to RabbitMQ: ",e);
            }

            return mapToResponse(savedActivity);
    }
    private ActivityResponse mapToResponse(Activity a){
        ActivityResponse response = new ActivityResponse();
        response.setId(a.getId());
        response.setUserId(a.getUserId());
        response.setType(a.getType());
        response.setDuration(a.getDuration());
        response.setCaloriesBurned(a.getCaloriesBurned());
        response.setStartTime(a.getStartTime());
        response.setAdditionalMetrics(a.getAdditionalMetrics());
        response.setCreatedAt(a.getCreatedAt());
        response.setUpdatedAt(a.getUpdatedAt());
        return response;
    }

    public String getName(String name) {
        Name saved = nameRepo.save(new Name(null, name));
        return saved.getId();
    }

    public List<ActivityResponse> getUserActivities(String userID) {
        List<Activity> activities = activityRepo.findByUserId(userID);
        return activities.stream()
                .map(this::mapToResponse)
                .toList();
    }

    public ActivityResponse getActivityById(String activityId) {
        Activity activity = activityRepo.findById(activityId).orElseThrow();
        return mapToResponse(activity);
    }
}
