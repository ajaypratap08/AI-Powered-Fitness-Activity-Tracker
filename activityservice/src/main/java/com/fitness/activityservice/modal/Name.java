package com.fitness.activityservice.modal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "name")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Name {
    @Id
    private String Id;
    private String name;
}
