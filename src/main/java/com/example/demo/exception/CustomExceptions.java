package com.example.demo.exception;

public class CustomExceptions {

    // Exception 1 : Email existe déjà
    public static class EmailAlreadyExistsException extends RuntimeException {
        public EmailAlreadyExistsException(String email) {
            super("Email already exists");
        }
    }

    // Exception 2 : Ressource non trouvée
    public static class ResourceNotFoundException extends RuntimeException {
        public ResourceNotFoundException(Long id) {
            super( "id non trouver");
        }
    }

    //lors du login si y'a un erreur
    public static class LoginUserNotFoundException extends RuntimeException {
        public LoginUserNotFoundException() {
            super( "Email ou mot de pass incorect ");
        }
    }



}
