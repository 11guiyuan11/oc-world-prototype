package com.ocreate.service;

import com.ocreate.dto.ChangePasswordRequest;
import com.ocreate.dto.LoginRequest;
import com.ocreate.dto.RegisterRequest;
import com.ocreate.vo.LoginVO;
import com.ocreate.vo.TokenVO;
import com.ocreate.vo.UserVO;

public interface AuthService {

    LoginVO register(RegisterRequest request);

    LoginVO login(LoginRequest request, boolean admin);

    TokenVO refresh(String refreshToken);

    void logout(String refreshToken);

    void logoutAll(Long userId);

    UserVO me(Long userId);

    void changePassword(Long userId, ChangePasswordRequest request);
}
