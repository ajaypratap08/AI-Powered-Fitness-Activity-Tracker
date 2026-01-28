//package com.fitness.gateway.user;
//
//import lombok.AllArgsConstructor;
//import lombok.Builder;
//import lombok.Data;
//import lombok.NoArgsConstructor;
//
//@Data
//@Builder
//@AllArgsConstructor
//@NoArgsConstructor
//public class RegisterRequest {
//    private String keycloakId;  // extracted from 'sub' claim
//    private String email;
//    private String firstName;
//    private String lastName;
//    private String password;    // dummy password or handled by logic
//}
package com.fitness.gateway.user;
import lombok.Data;

@Data
public class RegisterRequest {
    private String keycloakId;
    private String email;
    private String password;
    private String firstName;
    private String lastName;
}
