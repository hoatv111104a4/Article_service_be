package com.example.article_management.service.implement;

import com.example.article_management.dto.request.UserCreationReq;
import com.example.article_management.dto.request.UserUpdateReq;
import com.example.article_management.dto.response.UserResponse;
import com.example.article_management.entity.Role;
import com.example.article_management.entity.User;
import com.example.article_management.enums.Status;
import com.example.article_management.exception.AppException;
import com.example.article_management.exception.Errorcode;
import com.example.article_management.mapper.UserMapper;
import com.example.article_management.repository.RoleRepository;
import com.example.article_management.repository.UserRepository;
import com.example.article_management.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceIpm implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    @Override
    public UserResponse addUser(UserCreationReq request){
        if (userRepository.existsByEmail(request.getEmail())) throw new AppException(Errorcode.EMAIL_EXISTED);
        if (userRepository.existsByPhone(request.getPhone())) throw new AppException(Errorcode.PHONE_EXISTED);
        User user = userMapper.toUser(request);
        Role role = roleRepository.findById(request.getRoleId()).orElseThrow(()-> new RuntimeException("Chức vụ không tồn tại"));
        user.setRole(role);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setStatus(Status.ACTIVE);
        User savedUser = userRepository.save(user);
        return userMapper.toUserResponse(savedUser);
    }

    @Override
    public Page<UserResponse> pageUser(String fullName, String email, UUID role, String status, LocalDateTime fromDate, LocalDateTime toDate, Pageable pageable){
        Status statusEnum = null;
        if (status !=null && !status.isEmpty()){
            try {
                statusEnum = Status.valueOf(status);
            } catch (IllegalArgumentException e) {
                throw new AppException(Errorcode.INVALID_STATUS);
            }
        }

        return userRepository.findUsersByFilters(fullName,email,role,statusEnum,fromDate,toDate,pageable).map(userMapper::toUserResponse);
    }

    @Override
    public UserResponse getMyInfo(){
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email).orElseThrow(()-> new AppException(Errorcode.USER_NOT_EXISTED));
        return userMapper.toUserResponse(user);
    }

    @Override
    public UserResponse getUserById(UUID id){
        User user = userRepository.findById(id).orElseThrow(()-> new AppException(Errorcode.USER_NOT_EXISTED));
        return userMapper.toUserResponse(user);
    }

    @Override
    public UserResponse updateUserById(UUID id, UserUpdateReq request){
        User user = userRepository.findById(id).orElseThrow(()-> new RuntimeException("User không tồn tại"));
        userMapper.updateUser(user,request);
        User updatedUser = userRepository.save(user);
        return userMapper.toUserResponse(updatedUser);

    }

    @Override
    public UserResponse deactiveUserById(UUID id){
        User user = userRepository.findById(id).orElseThrow(()-> new RuntimeException("User không tồn tại"));
        user.setStatus(Status.INACTIVE);
        userRepository.save(user);
        return userMapper.toUserResponse(user);
    }
}
