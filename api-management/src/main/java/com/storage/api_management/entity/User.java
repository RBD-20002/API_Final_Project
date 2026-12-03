package com.storage.api_management.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "users")
public class User {

    @Id
    private String idUser;
    private String userName;

    @Indexed(unique = true)
    private String userEmail;

    private String userPassword;
}