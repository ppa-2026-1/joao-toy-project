package com.example.demo.model;

import java.util.HashSet;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.client.RestClient;

import com.example.demo.model.dto.NewTicketDTO;
import com.example.demo.model.dto.NewUserDTO;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.entity.Profile;
import com.example.demo.repository.entity.Role;
import com.example.demo.repository.entity.User;

import jakarta.validation.Valid;

@Validated
@Service
public class UserService {

    private UserRepository userRepository;
    private RoleRepository roleRepository;
    private BCryptPasswordEncoder passwordEncoder;
    private Set<String> defaultRoles;
    private final RestClient restClient;

    public UserService(
            UserRepository userRepository, 
            RoleRepository roleRepository,
            RestClient.Builder restClientBuilder,
            @Value("${app.user.default.roles}"
            ) Set<String> defaultRoles) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;   
        this.passwordEncoder = new BCryptPasswordEncoder();
        this.defaultRoles = defaultRoles;
        this.restClient = restClientBuilder.baseUrl("http://localhost:8080").build();
    }
    
                       // este objeto deve ser válido
    public void registerNewUser(@Valid NewUserDTO newUser) {

        userRepository.findByHandle(newUser.handle())
            .ifPresent(user -> {
                throw new IllegalArgumentException("Usuário com o nome " + newUser.handle() + " já existe");
            });

        User user = new User();
        
        user.setEmail(newUser.email());
        user.setHandle(newUser.handle() != null ? newUser.handle() : generateHandle(newUser.email()));
        user.setPassword(passwordEncoder.encode(newUser.password()));
        
        Set<Role> roles = new HashSet<>();
        
        roles.addAll(roleRepository.findByNameIn(defaultRoles));

        Set<Role> additionalRoles = roleRepository.findByNameIn(newUser.roles());
        if (additionalRoles.size() != newUser.roles().size()) {
            throw new IllegalArgumentException("Alguns papéis não existem");
        }

        if (roles.isEmpty()) {
            throw new IllegalArgumentException("O usuário deve ter pelo menos um papel");
        }

        user.setRoles(roles);

        Profile profile = new Profile();
        
        profile.setName(newUser.name());
        profile.setCompany(newUser.company());
        profile.setType(newUser.type() != null ? newUser.type() : Profile.AccountType.FREE);

        profile.setUser(user);
        user.setProfile(profile);

        userRepository.save(user);

        //criar ticket

        NewTicketDTO ticketRequest = new NewTicketDTO(
            "INSTALAR",
            "workstation",
            "Precisa-se instalar um workstation para o novo usuario " + user.getHandle(),
            user.getId(),
            user.getId(),
            user.getId()

        );

        // 2. Faz a requisição POST síncrona para o microserviço externo
        try {
            restClient.post()
                .uri("/api/v1/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .body(ticketRequest)
                .retrieve()
                .toBodilessEntity(); // Executa o envio (ignora o corpo da resposta se for apenas 201 Created)
                
            System.out.println("Ticket enviado com sucesso para o microserviço!");
        } catch (Exception e) {
            // Trate o erro caso o microserviço externo esteja fora do ar
            System.err.println("Falha ao enviar ticket para o microserviço: " + e.getMessage());
            // Dependendo da regra de negócio, você pode lançar uma exceção para dar Rollback no usuário
        }
    }


    private String generateHandle(String email) {
        String[] parts = email.split("@");
        String handle = parts[0];
        int i = 1;
        while (userRepository.existsByHandle(handle)) {
            handle = parts[0] + i++;
        }
        return handle;
    }
}
