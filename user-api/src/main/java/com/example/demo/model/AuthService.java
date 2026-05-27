package com.example.demo.model;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.UsersTokensRepository;
import com.example.demo.repository.entity.UserToken;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder;
    private final UsersTokensRepository tokenRepository;
    
    private final Set<String> blacklistedTokens = ConcurrentHashMap.newKeySet();
    private static final String SECRET_KEY = "ChaveSecreta1212"; 
    
    public AuthService(UserRepository userRepository, UsersTokensRepository tokenRepository) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.encoder = new BCryptPasswordEncoder();
    }

    public String validateToken(String token) {
        if (token == null || token.isBlank() || blacklistedTokens.contains(token)) {
            return null;
        }

        var tokenOpt = tokenRepository.findByToken(token.trim());
        if (tokenOpt.isEmpty()) {
            return null;
        }

        var userToken = tokenOpt.get();

        if (userToken.getExpirationDate().isBefore(LocalDateTime.now())) {
            blacklistedTokens.add(token);
            tokenRepository.delete(userToken);
            return null;
        }

        try {
            return userToken.getUser().getHandle(); 
        } catch (Exception e) {
            return null; 
        }
    }

    public String login(String username, String password) {
        var userOpt = userRepository.findByHandle(username);
        String userPasswordHash = userOpt.isPresent() ? userOpt.get().getPassword() : "dummy_hash_for_timing_protection";
        boolean passwordMatches = encoder.matches(password, userPasswordHash);

        if (userOpt.isEmpty() || !passwordMatches) {
            throw new IllegalArgumentException("Usuário ou senha inválidos");
        }

        var user = userOpt.get();
        var now = LocalDateTime.now();


        var validTokenOpt = tokenRepository.findFirstByUserAndExpirationDateAfterOrderByCreatedAtDesc(user, now);
        if (validTokenOpt.isPresent()) {

            return validTokenOpt.get().getToken();
        }

        String tokenPayload = username + ":" + System.currentTimeMillis();
        String token = gerarToken(tokenPayload);
        var expirationTime = now.plusHours(2);

        UserToken userToken = new UserToken();
        userToken.setToken(token);
        userToken.setUser(user); 
        userToken.setExpirationDate(expirationTime);
        userToken.setCreatedAt(now);

        tokenRepository.save(userToken);

        return token;
    }

    public String gerarToken(String username) {
        try {
            return encript(username);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao gerar token de segurança", e);
        }
    }

    public void logout(String token) {
        if (token != null && !token.isBlank()) {
            blacklistedTokens.add(token);
            tokenRepository.findByToken(token).ifPresent(tokenRepository::delete);
        }
    }

    private String encript(String texto) throws Exception {
        SecretKeySpec chaveSpec = new SecretKeySpec(SECRET_KEY.getBytes(StandardCharsets.UTF_8), "AES");
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, chaveSpec);
        
        byte[] bytesCriptografados = cipher.doFinal(texto.getBytes(StandardCharsets.UTF_8));
        return Base64.getUrlEncoder().encodeToString(bytesCriptografados);
    }
}