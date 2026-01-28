package com.fitness.activityservice.repo;

import com.fitness.activityservice.modal.Name;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NameRepo extends MongoRepository<Name,String> {
}
