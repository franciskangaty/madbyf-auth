# 0101 config: security: implementation

## Done
- Authorization server security configuration with form login, one-time-token login and WebAuthn/passkey support.
- `AuthorizationConfig` supplies the authorization-server settings and JWK source; `WebAuthnProperties` binds the custom WebAuthn settings from `application-security-auth.yaml`.
- `SecurityConfigTest` covers default login/OTT/WebAuthn options, authentication flows, redirect behavior, authorization-server metadata and JWKS.
- Files: 
- `src/main/java/com/madbyf/auth/config/security/SecurityConfig.java`
- `src/main/java/com/madbyf/auth/config/security/WebAuthnProperties.java`
- `src/main/java/com/madbyf/auth/config/server/AuthorizationConfig.java`
- `src/main/resources/application-security-auth.yaml`
- `src/test/java/com/madbyf/auth/config/SecurityConfigTest.java`
- `SecurityConfigTest` passed with the targeted Maven run.

## Differences from the plan
- Implemented uniformly and merged into `test` before the job documentation was written. No pre-implementation plan artifacts were recorded; the owner accepted the previous implementation because the tests passed.
- Custom security properties stay limited to WebAuthn settings that standard Spring Boot properties do not cover.

## Not done or not tested
- Only the targeted `SecurityConfigTest` run is recorded for this job; full `mvn verify` was not rerun.
