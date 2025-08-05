package code.with.yeshar.elearning_platform.controller;
import code.with.yeshar.elearning_platform.dto.LoginRequest;
import code.with.yeshar.elearning_platform.model.User;
import code.with.yeshar.elearning_platform.repository.UserRepository;
import code.with.yeshar.elearning_platform.utility.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JWTUtility jwtUtil;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder, JWTUtility jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody LoginRequest request) {
        Optional<User> userOpt = userRepository.findByUsername(request.getUsername());
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());
                Map<String, String> response = new HashMap<>();
                response.put("token", token);
                response.put("role", user.getRole().name());
                return response;
            }
        }
        throw new RuntimeException("Invalid username or password");
    }
}
