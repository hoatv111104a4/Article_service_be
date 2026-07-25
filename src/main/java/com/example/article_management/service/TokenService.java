package com.example.article_management.service;

import com.example.article_management.dto.request.IntrospectRequest;
import com.example.article_management.dto.response.IntrospectResponse;
import com.example.article_management.entity.Role;
import com.example.article_management.entity.User;
import com.example.article_management.exception.AppException;
import com.example.article_management.exception.Errorcode;
import com.example.article_management.repository.InvalidatedTokenRepository;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.StringJoiner;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TokenService {

    // Repository lưu danh sách token đã bị thu hồi (logout/blacklist)
    private final InvalidatedTokenRepository invalidatedTokenRepository;

    // Secret key dùng để ký và xác thực JWT
    @Value("${jwt.signerKey}")
    private String signerKey;

    // Thời gian sống của access token
    @Value("${jwt.valid-duration}")
    private long validDuration;

    // Khoảng thời gian cho phép refresh token
    @Value("${jwt.refreshable-duration}")
    private long refreshableDuration;


    // Kiểm tra token còn hợp lệ hay không
    public IntrospectResponse introspect(IntrospectRequest request) throws ParseException, JOSEException {

        boolean valid = true;

        try {
            verifyToken(request.getToken(), false);
        } catch (Exception e) {
            valid = false;
        }

        return IntrospectResponse.builder().valid(valid).build();
    }


    // Tạo JWT chứa thông tin định danh và quyền người dùng
    public String generateToken(User user) {

        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder().subject(user.getEmail())
                .issueTime(new Date())          // thời điểm tạo
                .expirationTime(new Date(Instant.now().plus(validDuration, ChronoUnit.SECONDS).toEpochMilli())).jwtID(UUID.randomUUID().toString()).claim("scope", buildScope(user)).claim("userId", user.getId()).build();

        SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS512), jwtClaimsSet);

        try {
            signedJWT.sign(new MACSigner(signerKey.getBytes()));

            return signedJWT.serialize();

        } catch (JOSEException e) {
            throw new RuntimeException(e);
        }
    }


    // Xác thực chữ ký, thời hạn và trạng thái token
    public SignedJWT verifyToken(String token, boolean isRefresh)

            throws ParseException, JOSEException {

        JWSVerifier verifier = new MACVerifier(signerKey.getBytes());

        SignedJWT signedJWT = SignedJWT.parse(token);

        boolean verified = signedJWT.verify(verifier);

        if (!verified) {
            throw new AppException(Errorcode.TOKEN_INVALIDATED);
        }
        String jwtId = signedJWT.getJWTClaimsSet().getJWTID();
        boolean exists = invalidatedTokenRepository.existsById(jwtId);
        if (exists){
            throw new AppException(Errorcode.TOKEN_INVALIDATED);
        }
        return signedJWT;
    }


    // Chuyển role sang định dạng Spring Security: ROLE_ADMIN
    private String buildScope(User user) {

        StringJoiner joiner = new StringJoiner(" ");

        Role role = user.getRole();

        if (role != null) {
            joiner.add("ROLE_" + role.getName());
        }

        return joiner.toString();
    }


}
