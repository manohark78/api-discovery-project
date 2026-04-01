# API Discovery Project

Java 11 + Spring Boot 2.7.8 + H2 file-based.

Run:

```bash
mvn spring-boot:run
```

Server:
- http://localhost:8090
- H2 console: /h2-console

Test scan with Postman:
- POST http://localhost:8090/api/v1/discovery/scan

Example body:

```json
{
  "baseUrl": "http://localhost:8090/mock",
  "jwtToken": "Bearer user-token",
  "seedPaths": ["/api/users", "/api/admin", "/api/orders", "/api/health"],
  "maxDepth": 1,
  "timeoutMs": 2500,
  "concurrency": 6,
  "methods": ["GET", "POST", "PUT", "DELETE"]
}
```

To test PROTECTED behavior:
- use token `Bearer user-token`
- `/mock/api/admin` will return 403

To test admin access:
- use token containing `admin`, e.g. `Bearer admin-token`
