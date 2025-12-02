package com.example.demo.security;

import com.example.demo.JWT.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

//C'est une classe fournie par Spring
//Garantit que ton filtre s'exécute UNE SEULE FOIS par requête
//Pourquoi important ? Sans ça, le filtre pourrait s'exécuter plusieurs fois pour la même requête (forwarding, redirections)
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {  // ← Ajoute le paramètre
        this.jwtService = jwtService;
    }

    //Cette méthode s'exécute pour CHAQUE requête HTTP.
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,       //La requête HTTP (tu peux lire les headers)
            HttpServletResponse response,     //La réponse HTTP (tu peux écrire dedans en cas d'erreur)
            FilterChain filterChain           // La chaîne de filtres (tu dois appeler `.doFilter()` pour laisser passer)
    ) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7); //On saute les 7 premiers caractères ("Bearer ") pour garder juste le token.

            String email = jwtService.extractEmail(token);
            boolean isValid = jwtService.isTokenValid(token);
            String role =  jwtService.extractRole(token);

            if (isValid && email != null) {
                UserDetails userDetails = User.builder()
                        .username(email)           //On met l'email extrait du token
                        .roles(role)               // on met le role
                        .password("")             //Le user est déjà authentifié par le token JWT, pas besoin de vérifier un password
                        .build();                 //Construit l'objet UserDetails final

                //réer un token d'authentification Spring
                //UsernamePasswordAuthenticationToken = L'objet que Spring Security utilise pour dire "cet utilisateur est authentifié".
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,                        //Les informations sur l'utilisateur (email, rôle)
                                null,                              //Normalement les "credentials" (password)
                                userDetails.getAuthorities()      //Les permissions de l'utilisateur ("USER")
                        );
                //SecurityContextHolder = Le registre global de Spring Security qui contient "qui est actuellement authentifié".
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        //Laisser passer la requête
        filterChain.doFilter(request, response);

    }
}
