package code.with.yeshar.elearning_platform.controller;

import code.with.yeshar.elearning_platform.dto.RegisterRequest;
import code.with.yeshar.elearning_platform.model.User;
import code.with.yeshar.elearning_platform.repository.UserRepository;
import code.with.yeshar.elearning_platform.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    private final UserRepository userRepository;

    public UserController(UserService userService, UserRepository userRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest registerRequest) {
        if (userService.existsByUsername(registerRequest.getUsername())) {
            return ResponseEntity.badRequest().body("Username is already taken!");
        }
        if (userService.existsByEmail(registerRequest.getEmail())) {
            return ResponseEntity.badRequest().body("Email is already in use!");
        }

        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setEmail(registerRequest.getEmail());
        user.setPassword(registerRequest.getPassword());
        user.setRole(registerRequest.getRole());

        User savedUser = userService.registerUser(user);
        // Never return the password
        savedUser.setPassword(null);

        return ResponseEntity.ok(savedUser);
//        return  ResponseEntity.ok(registerRequest.getPassword());
    }

    @GetMapping("/me")
    public User getMe(Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userRepository.findByUsername(username);
        return userOpt.orElse(null); // Or throw an error if not found
    }
}
