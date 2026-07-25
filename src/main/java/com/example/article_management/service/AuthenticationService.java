package com.example.article_management.service;

import com.example.article_management.dto.request.AuthenticationRequest;
import com.example.article_management.dto.request.IntrospectRequest;
import com.example.article_management.dto.request.LogoutRequest;
import com.example.article_management.dto.request.RefreshRequest;
import com.example.article_management.dto.response.AuthenticationResponse;
import com.example.article_management.dto.response.IntrospectResponse;
import com.nimbusds.jose.JOSEException;

import java.text.ParseException;

public interface AuthenticationService {
    public AuthenticationResponse authenticate(AuthenticationRequest request);

    public void logout(LogoutRequest request) throws ParseException,JOSEException;

    public AuthenticationResponse  refreshToken(RefreshRequest request) throws ParseException,JOSEException;
}
