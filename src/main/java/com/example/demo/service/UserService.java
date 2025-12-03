package com.example.demo.service;

import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.exception.CustomExceptions;
import com.example.demo.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /*Pourquoi Optional ?
    Au lieu de retourner null (qui peut causer des NullPointerException),
    on retourne un Optional qui dit explicitement : "Cette valeur peut être absente".*/
    public Optional<User> findByEmail(String email){
        return userRepository.findByEmail(email);
    }
    public User CreateUser(User user) {
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new CustomExceptions.EmailAlreadyExistsException(user.getEmail());
        }
        if (user.getRole() == null) {
            user.setRole(Role.USER);  // ✅ Par défaut si pas spécifié
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    public Optional<User> LoginUser(String email, String password) {
        Optional<User> user = userRepository.findByEmail(email);
        if(user.isEmpty()){
            throw new CustomExceptions.LoginUserNotFoundException();
        }
        if(!passwordEncoder.matches(password,user.get().getPassword())){
            throw new CustomExceptions.LoginUserNotFoundException();
        }
        return user;
    }


    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> getUserById(Long id){
        return userRepository.findById(id);
    }

    public void deleteUser(Long id){
        if(userRepository.findById(id).isPresent()){
            userRepository.deleteById(id);
        }else {
            throw new CustomExceptions.ResourceNotFoundException(id);
        }

    }

}
