package com.example.hr_management_system.service;

import com.example.hr_management_system.dto.AuthTokenResponse;
import com.example.hr_management_system.dto.LoginRequest;
import com.example.hr_management_system.dto.RefreshResult;
import com.example.hr_management_system.entity.RefreshToken;
import com.example.hr_management_system.entity.User;
import com.example.hr_management_system.repository.RefreshTokenRepository;
import com.example.hr_management_system.repository.UserRepository;
import com.example.hr_management_system.security.CustomUserDetailsService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;

    private final RefreshTokenService refreshTokenService;

    private final RefreshTokenRepository refreshTokenRepository;

    private final JwtService jwtService;

    private final CustomUserDetailsService customUserDetailsService;

    private final UserRepository userRepository;

    public AuthenticationService(
            AuthenticationManager authenticationManager,
            RefreshTokenService refreshTokenService,
            RefreshTokenRepository refreshTokenRepository,
            CustomUserDetailsService customUserDetailsService,
            JwtService jwtService,
            UserRepository userRepository) {

        this.authenticationManager = authenticationManager;
        this.refreshTokenService = refreshTokenService;
        this.refreshTokenRepository = refreshTokenRepository;
        this.customUserDetailsService = customUserDetailsService;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }



    @Transactional
    public RefreshResult refreshAccessToken(String rawRefreshToken) {
        RefreshToken oldToken = refreshTokenService.validateAndLock(rawRefreshToken);

        //Token does not exist
        if (oldToken == null) {
            return RefreshResult.failure();
        }

        //Token was previously revoked
        //Revoke all sessions belonging to this family
        if (oldToken.isRevoked()) {
            refreshTokenRepository.revokeTokenFamily(
                    oldToken.getTokenFamilyId()
            );

            return RefreshResult.failure();
        }

        //Expired Token
        if (!oldToken.getExpiresAt().isAfter(LocalDateTime.now())) {
            oldToken.setRevoked(true);
            return RefreshResult.failure();
        }

        User user = oldToken.getUser();

        //Reject disabled accounts
        if (!user.isEnabled()) {
            refreshTokenRepository.revokeTokenFamily(oldToken.getTokenFamilyId());

            return RefreshResult.failure();
        }

        //Revoke Previous Token
        oldToken.setRevoked(true);

        //Generate new Refresh Token
        String newRefreshToken = refreshTokenService.createRefreshToken(user,
                oldToken.getTokenFamilyId());

        // Load Spring Security UserDetails using the user's email
        UserDetails userDetails =
                customUserDetailsService.loadUserByUsername(user.getEmail());

        // Generate a new access token using the existing JwtService method
        String newAccessToken =
                jwtService.generatedToken(userDetails);

        //Prepare response
        AuthTokenResponse response = new AuthTokenResponse(
                newAccessToken,
                newRefreshToken,
                "Bearer",
                jwtService.getExpiration() );

        return RefreshResult.success(response);

    }
    @Transactional
    public boolean logout(String rawRefreshToken){
        RefreshToken token = refreshTokenService.validateAndLock(rawRefreshToken);

        if (token == null || token.isRevoked()) {
            return false;
        }
        token.setRevoked(true);

        return true;

    }

//    public LoginResponse login(LoginRequest request) {
//
//        Authentication authentication = authenticationManager.authenticate(
//                new UsernamePasswordAuthenticationToken(
//                        request.email(),
//                        request.password()
//                )
//        );
//
//        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
//
//        String token = jwtService.generatedToken(userDetails);
//
//        return new LoginResponse(
//                token,
//                "Bearer",
//                jwtService.getExpiration()
//        );
//    }

    @Transactional
    public AuthTokenResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        User user = userRepository.findByEmailIgnoreCase(userDetails.getUsername())
                .orElseThrow();

        return new AuthTokenResponse(
                jwtService.generatedToken(userDetails),
                refreshTokenService.createRefreshToken(user, UUID.randomUUID()),
                "Bearer",
                jwtService.getExpiration());
    }

}
