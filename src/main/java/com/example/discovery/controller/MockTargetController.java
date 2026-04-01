package com.example.discovery.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

@RestController
@RequestMapping("/mock/api")
public class MockTargetController {

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("service", "mock-target");
        map.put("status", "UP");
        return map;
    }

    @GetMapping("/users")
    public Map<String, Object> users(HttpServletRequest request) {
        requireAuth(request);
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("items", Arrays.asList(
                user(1, "alice"),
                user(2, "bob")
        ));
        return map;
    }

    @PostMapping("/users")
    public ResponseEntity<Map<String, Object>> createUser(@RequestBody(required = false) Map<String, Object> body,
                                                          HttpServletRequest request) {
        requireAuth(request);
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("created", true);
        resp.put("input", body == null ? Collections.emptyMap() : body);
        return ResponseEntity.status(201).body(resp);
    }

    @GetMapping("/users/{id}")
    public Map<String, Object> userById(@PathVariable String id, HttpServletRequest request) {
        requireAuth(request);
        return user(id, "user-" + id);
    }

    @PutMapping("/users/{id}")
    public Map<String, Object> updateUser(@PathVariable String id, @RequestBody(required = false) Map<String, Object> body, HttpServletRequest request) {
        requireAuth(request);
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("updated", true);
        resp.put("id", id);
        resp.put("input", body == null ? Collections.emptyMap() : body);
        return resp;
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable String id, HttpServletRequest request) {
        requireAuth(request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/users/search")
    public Map<String, Object> search(@RequestParam(required = false) String q, HttpServletRequest request) {
        requireAuth(request);
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("query", q);
        resp.put("hits", Collections.singletonList(user(1, "alice")));
        return resp;
    }

    @GetMapping("/admin")
    public Map<String, Object> admin(HttpServletRequest request) {
        String auth = Optional.ofNullable(request.getHeader("Authorization")).orElse("").toLowerCase(Locale.ROOT);
        if (!auth.contains("admin")) {
            throw new ForbiddenException();
        }
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("panel", "admin");
        resp.put("status", "ready");
        return resp;
    }

    @GetMapping("/orders")
    public Map<String, Object> orders(HttpServletRequest request) {
        requireAuth(request);
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("orders", Arrays.asList(
                order("ORD-1", 1250),
                order("ORD-2", 980)
        ));
        return resp;
    }

    @GetMapping("/orders/{id}")
    public Map<String, Object> orderById(@PathVariable String id, HttpServletRequest request) {
        requireAuth(request);
        return order(id, 999);
    }

    private void requireAuth(HttpServletRequest request) {
        String auth = Optional.ofNullable(request.getHeader("Authorization")).orElse("");
        if (auth.trim().isEmpty()) {
            throw new UnauthorizedException();
        }
    }

    private Map<String, Object> user(Object id, String name) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id);
        m.put("name", name);
        return m;
    }

    private Map<String, Object> order(String id, int amount) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id);
        m.put("amount", amount);
        return m;
    }

    @ResponseStatus(org.springframework.http.HttpStatus.UNAUTHORIZED)
    static class UnauthorizedException extends RuntimeException {}

    @ResponseStatus(org.springframework.http.HttpStatus.FORBIDDEN)
    static class ForbiddenException extends RuntimeException {}
}
