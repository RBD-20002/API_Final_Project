package com.storage.api_management.service;

import com.storage.api_management.dto.UserCreateDTO;
import com.storage.api_management.dto.UserLoginDTO;
import com.storage.api_management.dto.UserResponseDTO;
import com.storage.api_management.entity.User;
import com.storage.api_management.repository.UserRepo;
import com.storage.api_management.security.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsersService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    public UserResponseDTO registerUser(UserCreateDTO dto){
        if(userRepo.findByUserEmail(dto.getUserEmail()).isPresent()){
            throw new RuntimeException("The email address is already registered");
        }

        User user = new User();
        user.setUserName(dto.getUserName());
        user.setUserEmail(dto.getUserEmail());
        user.setUserPassword(passwordEncoder.encode(dto.getUserPassword()));
        User saveUser = userRepo.save(user);

        String token = jwtService.generationToken(saveUser.getIdUser(), saveUser.getUserEmail());

        return new UserResponseDTO(saveUser.getIdUser(), saveUser.getUserName(), saveUser.getUserEmail(), token);
    }

    public UserResponseDTO login(UserLoginDTO dto){
        User user = userRepo.findByUserEmail(dto.getUserEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if(!passwordEncoder.matches(dto.getUserPassword(), user.getUserPassword())){
            throw new RuntimeException("Incorrect password");
        }

        String token = jwtService.generationToken(user.getIdUser(), user.getUserEmail());

        return new UserResponseDTO(user.getIdUser(), user.getUserName(), user.getUserEmail(), token);
    }
}