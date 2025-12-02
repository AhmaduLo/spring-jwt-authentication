package com.example.demo.controller;

import com.example.demo.JWT.JwtService;
import com.example.demo.dto.ErrorResponse;
import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.LoginResponse;
import com.example.demo.dto.UserResponse;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
public class UserController {


    private final JwtService jwtService;

    private final UserService userService;

    public UserController(JwtService jwtService, UserService userService) {
        this.jwtService = jwtService;
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> createUser(@RequestBody  @Valid User user){
        try{
            User createUser = userService.CreateUser(user); // Appelle le service
            return new ResponseEntity<>(createUser, HttpStatus.CREATED); // 201 + user
            } catch ( RuntimeException e){
            ErrorResponse error = new ErrorResponse("Email existe deja", 400);
            return new ResponseEntity<>(error,HttpStatus.BAD_REQUEST); // 400 si erreur
        }
    }

    @PostMapping("/login")
   public ResponseEntity<?> login(@RequestBody @Valid LoginRequest loginRequest){
        try{

       Optional<User> authenticatedUser = userService.LoginUser(loginRequest.getEmail(), loginRequest.getPassword());
       String token = jwtService.generateToken(authenticatedUser.get().getEmail(), authenticatedUser.get().getRole());

       LoginResponse loginResponse = new LoginResponse(token,authenticatedUser.get().getEmail());

       return new ResponseEntity<>(loginResponse, HttpStatus.OK);

        } catch ( RuntimeException e){
            ErrorResponse error = new ErrorResponse("Email ou mot de pass incoreect", 401);
            return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
        }

    }

    
    @GetMapping("/search")
    public ResponseEntity<?>findByEmail(@RequestParam("email") String email){
        Optional<User> user = userService.findByEmail(email);
        if(user.isPresent()){
            User u = user.get();
            UserResponse response = new UserResponse(u.getId(), u.getName(), u.getEmail(),u.getRole(), u.getCreatedAt().toString());
            return new ResponseEntity<>(response, HttpStatus.OK);
        }
        ErrorResponse error = new ErrorResponse("user non trouver", 404);
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers(){
       List<User> users = userService.getAllUsers();
       return new ResponseEntity<>(users, HttpStatus.OK);
    }


    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id){
        Optional<User> users = userService.getUserById(id);
        if(!users.isEmpty()){
            return new ResponseEntity<>(users.get(), HttpStatus.OK);
        }
        ErrorResponse error = new ErrorResponse("id non trouver", 404);
        return new ResponseEntity<>(error,HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUserById(@PathVariable Long id){
        try{
           userService.deleteUser(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }catch (RuntimeException e){
            ErrorResponse error = new ErrorResponse("id existe pas", 400);
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }


    @GetMapping("/test-jwt")
    public String testJwt() {
        String token = jwtService.generateToken("test@test.com", Role.valueOf("USER"));
        boolean valid = jwtService.isTokenValid(token);
        String email = jwtService.extractEmail(token);

        return "Token: " + token + "\nValid: " + valid + "\nEmail: " + email;
    }



}
