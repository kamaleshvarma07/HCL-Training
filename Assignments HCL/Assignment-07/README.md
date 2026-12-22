# Assignment 7 — Spring Security and JWT

Assignment (1).pdf, pages 2–3. This independent Java 21 and Spring Boot 3.5.12 exercise uses two in-memory test accounts. Each role has its own dashboard.

## Login and protected request flow

```mermaid
flowchart TD
    A[Client sends POST /login with test credentials] --> B{BCrypt password matches account?}
    B -->|No| C[401 Unauthorized]
    B -->|Yes| D[Sign JWT with subject, role, issuer and ten-minute expiry]
    D --> E[Client sends GET with Authorization Bearer token]
    E --> F{Signature, issuer and time checks pass?}
    F -->|No or missing token| C
    F -->|Yes| G{Signed role matches requested route?}
    G -->|No| H[403 Forbidden]
    G -->|Yes| I[200 Dashboard response]
```

Authentication establishes identity. POST /login is public so a caller can submit credentials without already having a token. Blank or missing fields produce 400. AccessController asks Spring's authentication manager to check credentials. Only a successful login returns an access_token.

Authorization decides access. On each protected request, Spring validates the token and reads its signed roles. SecurityConfig checks ROLE_STUDENT for GET /student and ROLE_ADMIN for GET /admin. An administrator does not automatically inherit student access. Unlisted routes are denied.

## Token safety

- **Expiry** — The server sets exp to 600 seconds after issue. At or after that time the token is rejected, even with a correct signature. A missing exp is also rejected. Log in again for a new token.
- **Signature** — HS256 uses a secret shared by this application's encoder and decoder. Spring verifies the signature over the header and payload before trusting the claims. Altered data fails verification. Signing does not encrypt the content. Never put passwords in claims.
- **Refresh tokens** — A stolen long-lived refresh token could repeatedly obtain new access tokens. This exercise issues none. If added, use protected storage, expiry, rotation with reuse detection and revocation on logout or compromise.

## Security review checklist

Sample reviewed: the SecurityConfig and AccessController in this submission. These are possible weaknesses to check and the actual controls or gaps found.

| Review question | Finding |
|---|---|
| Could an anonymous caller reach a dashboard? | Both GET routes require a specific role. Only POST /login is public. |
| Could a caller choose an admin role during login? | The login fields are username and password. Authorities come from the server's test accounts. |
| Could a modified or expired token be accepted? | The decoder restricts the algorithm to HS256 and checks signature, issuer and time, including mandatory expiry. |
| Are credentials or signing keys embedded in source? | Test passwords come from the environment and are hashed in memory. The random signing key changes at restart, invalidating old tokens. |
| Could browser cookies silently authenticate a request? | The API uses explicit bearer headers and stateless sessions. Revisit CSRF protection if adding cookie authentication. |
| Are repeated login attempts limited? | Open gap. No rate limiter is configured. Add throttling before external deployment. |
| Are credentials encrypted in transit? | Open gap. The demo binds to loopback over HTTP. Require HTTPS before network use. |
| Can a single stolen token be revoked immediately? | Open gap. No individual revocation list exists. A token can be replayed until expiry or key replacement. |
| Is the intended recipient checked? | Open gap. This single-service demo does not check audience. Validate audience before sharing an issuer across APIs. |

## Run locally

From this folder with Java 21 and Maven, run `mvn test`. Tests create fresh random passwords and need no environment setup.

For a manual demo in PowerShell, choose two different temporary test passwords when prompted. Do not use real credentials or submit token output.

```powershell
$env:STUDENT_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'Student test password' -AsSecureString)).Password
$env:ADMIN_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'Admin test password' -AsSecureString)).Password
mvn spring-boot:run
```

Use a REST client with base URL http://127.0.0.1:8080. POST JSON to /login using username student or admin and the corresponding password field. Use the returned access_token as a Bearer token for the matching GET endpoint. Close the demo shell afterwards to discard its environment variables.

## Endpoint test evidence

Maven Surefire, Java 21, 21 December 2026. **BUILD SUCCESS — 10 tests, 0 failures, 0 errors, 0 skipped.** MockMvc exercised the application context with Spring Security filters enabled. No live network server was used.

| AccessTest method | Observed assertions |
|---|---|
| studentAccess | POST /login 200, lifetime 600 seconds, GET /student 200 with student dashboard, GET /admin 403 |
| adminAccess | POST /login 200, lifetime 600 seconds, GET /admin 200 with admin dashboard, GET /student 403 |
| invalidLogin | Wrong password and unknown username 401, blank password 400 |
| missingOrMalformedToken (2 cases) | Both dashboards returned 401 for absent and malformed tokens |
| changedSignature | GET /student 401 after changing the signature |
| rejectedClaims (4 cases) | GET /student 401 for expired, expiring now, missing expiry and incorrect issuer |

Test source: [AccessTest.java](src/test/java/com/hcltraining/assignment07/AccessTest.java). Maven regenerates the local report at `target/surefire-reports/com.hcltraining.assignment07.AccessTest.txt`.

AI assistance was used to draft the application, comments, documentation and tests. Verification included comparing the work with the PDF and running the automated suite. Manual REST client steps were not executed.

Further reading: [Spring Security JWT validation](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html) and [RFC 9700 refresh-token protection](https://www.rfc-editor.org/rfc/rfc9700.html#section-4.14).
