package com.fitness.activityservice.controller;

import com.fitness.activityservice.dto.ActivityRequest;
import com.fitness.activityservice.dto.ActivityResponse;
import com.fitness.activityservice.service.ActivityService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@AllArgsConstructor //new
@RequestMapping("/api/activities")
public class ActivityController {
@Autowired
    private ActivityService activityService;

        @PostMapping
    public ResponseEntity<ActivityResponse> trackActivity(@RequestBody ActivityRequest request){
            return ResponseEntity.ok((ActivityResponse) activityService.trackActivity(request));
        }

//    @GetMapping
//    public ResponseEntity<List<ActivityResponse>> getUserActivities(@RequestHeader("User-ID") String userID){
//        return ResponseEntity.ok((List<ActivityResponse>) activityService.getUserActivities(userID));
//    }
@GetMapping
public ResponseEntity<List<ActivityResponse>> getUserActivities(
        @RequestHeader(value = "User-ID", required = false, defaultValue = "guest") String userID) {
    List<ActivityResponse> activities = activityService.getUserActivities(userID);
    return ResponseEntity.ok(activities);
}
    @GetMapping("/{activityId}")
    public ResponseEntity<ActivityResponse> getActivityById(@PathVariable String activityId){
        return ResponseEntity.ok(activityService.getActivityById(activityId));
    }

        @GetMapping("/name")
        public String name(){
            return "Working...";
        }
}
