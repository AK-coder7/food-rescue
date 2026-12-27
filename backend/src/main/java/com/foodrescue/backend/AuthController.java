package com.foodrescue.backend;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    public record Request(String username, String password, String role) {}

    private final AccountRepository accounts;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthController(AccountRepository accounts) {
        this.accounts = accounts;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody Request r) {
        boolean validRole = "NGO".equals(r.role()) || "RESTAURANT".equals(r.role());
        if (r.username() == null || r.username().isBlank() || r.password() == null
                || r.password().length() < 8 || r.password().getBytes().length > 72 || !validRole) {
            return ResponseEntity.badRequest().body("Check username, password and role");
        }
        if (accounts.findByUsername(r.username()).isPresent()) {
            return ResponseEntity.status(409).body("Username already taken");
        }
        Account account = new Account();
        account.username = r.username();
        account.passwordHash = encoder.encode(r.password());
        account.role = r.role();
        accounts.save(account);
        return ResponseEntity.ok("Registered");
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody Request r, jakarta.servlet.http.HttpServletRequest http) {
        var account = accounts.findByUsername(r.username());
        if (r.password() != null && account.isPresent()
                && encoder.matches(r.password(), account.get().passwordHash)) {
            var session = http.getSession(); http.changeSessionId(); session.setAttribute("username", account.get().username); session.setAttribute("role", account.get().role); return ResponseEntity.ok("Logged in as " + account.get().role);
        }
        return ResponseEntity.status(401).body("Wrong username or password");
    }
}

