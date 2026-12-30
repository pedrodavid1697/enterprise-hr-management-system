package com.example.hr_management_system.security;

import com.example.hr_management_system.entity.User;
import com.example.hr_management_system.repository.UserRepository;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {

        User user = userRepository.findByEmailIgnoreCase(email).orElseThrow( () ->
                new UsernameNotFoundException("User not found" )
        );

        return org.springframework.security.core.userdetails.User.withUsername(user.getEmail())
                .password(user.getPasswordHash())
//                .authorities(
//                        user.getRoles()
//                                .stream()
//                                .map(role ->
//                                        new SimpleGrantedAuthority(
//                                                role.getRoleName()
//                                        )
//                                )
//                                .toList()
//                )
                .disabled(!user.isEnabled())
                .authorities(
                        user.getRoles()
                                .stream()
                                .map(role -> role.getRoleName() )
                                .toArray(String[]::new)
                )
                .build();
    }
}
