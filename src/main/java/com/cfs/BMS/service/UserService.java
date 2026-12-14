package com.cfs.BMS.service;

import com.cfs.BMS.dto.AuthResponse;
import com.cfs.BMS.dto.LoginRequest;
import com.cfs.BMS.dto.UserRequest;
import com.cfs.BMS.entity.User;
import com.cfs.BMS.enums.Role;
import com.cfs.BMS.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class UserService {

    private static final Pattern BCRYPT = Pattern.compile("^\\$2[aby]\\$\\d{2}\\$.{53}$");
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final int MIN_PASSWORD_LENGTH = 8;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public static boolean isHashed(String password)
    {
        return password != null && BCRYPT.matcher(password).matches();
    }

    //register
    public AuthResponse register(UserRequest request)
    {
        if(request.getName()==null || request.getName().isBlank())
        {
            throw new RuntimeException("Name is required");
        }
        if(request.getEmail()==null || !EMAIL.matcher(request.getEmail().trim()).matches())
        {
            throw new RuntimeException("A valid email is required");
        }
        if(request.getPassword()==null || request.getPassword().length()<MIN_PASSWORD_LENGTH)
        {
            throw new RuntimeException("Password must be at least "+MIN_PASSWORD_LENGTH+" characters");
        }
        String email=request.getEmail().trim().toLowerCase();
        if(userRepository.existsByEmail(email))
        {
            throw new RuntimeException("Email already exists: "+email);
        }
        User user=User.builder()
                .name(request.getName().trim())
                .email(email)
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role(Role.USER)          // everyone who registers is a normal user
                .build();
        return toAuthResponse(userRepository.save(user));
    }

    //login
    public AuthResponse login(LoginRequest request)
    {
        // same message for "no such email" and "wrong password" so nobody can find out which emails exist
        BadCredentialsException invalid=new BadCredentialsException("Invalid email or password");
        if(request.getEmail()==null || request.getPassword()==null)
        {
            throw invalid;
        }
        User user=userRepository.findByEmail(request.getEmail().trim()).orElseThrow(()->invalid);
        if(!passwordMatches(user,request.getPassword()))
        {
            throw invalid;
        }
        return toAuthResponse(user);
    }

    private boolean passwordMatches(User user, String rawPassword)
    {
        String stored=user.getPassword();
        if(isHashed(stored))
        {
            return passwordEncoder.matches(rawPassword,stored);
        }
        // old plain-text password (e.g. data re-imported from BMS.sql): check it, then upgrade it to a hash
        boolean same=MessageDigest.isEqual(
                stored.getBytes(StandardCharsets.UTF_8),rawPassword.getBytes(StandardCharsets.UTF_8));
        if(same)
        {
            user.setPassword(passwordEncoder.encode(rawPassword));
            userRepository.save(user);
        }
        return same;
    }

    private AuthResponse toAuthResponse(User user)
    {
        Role role=user.getRole()==null ? Role.USER : user.getRole();
        return new AuthResponse(user.getId(),user.getName(),user.getEmail(),role.name(),jwtService.createToken(user));
    }

    public List<User> getAllUser(){
        return userRepository.findAll();
    }

    public User getUserById(Long id)
    {
        return userRepository.findById(id)
                .orElseThrow(()->new RuntimeException("User not found with id: "+id));
    }
}
