package com.example.article_management.service.implement;

import com.example.article_management.dto.request.AuthenticationRequest;
import com.example.article_management.dto.request.LogoutRequest;
import com.example.article_management.dto.request.RefreshRequest;
import com.example.article_management.dto.response.AuthenticationResponse;
import com.example.article_management.entity.InvalidatedToken;
import com.example.article_management.entity.User;
import com.example.article_management.enums.Status;
import com.example.article_management.exception.AppException;
import com.example.article_management.exception.Errorcode;
import com.example.article_management.repository.InvalidatedTokenRepository;
import com.example.article_management.repository.UserRepository;
import com.example.article_management.service.AuthenticationService;
import com.example.article_management.service.TokenService;
import com.nimbusds.jose.JOSEException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceIpm
        implements AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final InvalidatedTokenRepository invalidatedTokenRepository;

    @Override
    public AuthenticationResponse authenticate(
            AuthenticationRequest request) {

        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(
                        () -> new AppException(
                                Errorcode.UNAUTHENTICATED
                        )
                );

        if (!Status.ACTIVE.equals(user.getStatus())) {
            return AuthenticationResponse.builder()
                    .authenticated(false)
                    .build();
        }

        boolean authenticated =
                passwordEncoder.matches(
                        request.getPassword(),
                        user.getPassword());

        if (!authenticated) {
            throw new AppException(
                    Errorcode.UNAUTHENTICATED);
        }

        String token =
                tokenService.generateToken(user);

        return AuthenticationResponse.builder()
                .authenticated(true)
                .token(token)
                .build();
    }

    @Override
    public void logout(LogoutRequest request) throws ParseException, JOSEException {

            var signToken = tokenService.verifyToken(request.getToken(), true);
            String jwtId = signToken.getJWTClaimsSet().getJWTID();
            Date expiryTime = signToken.getJWTClaimsSet().getExpirationTime();
            InvalidatedToken invalidatedToken = InvalidatedToken.builder()
                                                                .id(jwtId)
                                                                .expiryTime(expiryTime)
                                                                .build();
            invalidatedTokenRepository.save(invalidatedToken);

    }

    public AuthenticationResponse  refreshToken(RefreshRequest request) throws ParseException,JOSEException{
        var signedJWT = tokenService.verifyToken(request.getToken(),true);
        var jit = signedJWT.getJWTClaimsSet().getJWTID();
        var expiryTime = signedJWT.getJWTClaimsSet().getExpirationTime();
        InvalidatedToken invalidatedToken = InvalidatedToken.builder()
                .id(jit)
                .expiryTime(expiryTime)
                                                            .build();
        invalidatedTokenRepository.save(invalidatedToken);
        var userEmail = signedJWT.getJWTClaimsSet().getSubject();
        var user = userRepository.findByEmail(userEmail).orElseThrow(()-> new AppException(Errorcode.USER_NOT_EXISTED)) ;
        var token = tokenService.generateToken(user);
        return AuthenticationResponse.builder()
                .token(token)
                .authenticated(true)
                                     .build();
    }

}
