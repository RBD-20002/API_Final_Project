package com.storage.api_management.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "users")
public class User {

    @Id
    private String idUser;
    private String userName;
    private String userEmail;
    private String userPassword;
}