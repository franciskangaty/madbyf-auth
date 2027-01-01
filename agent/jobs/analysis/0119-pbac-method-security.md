# 0119 Centralized PBAC and Spring Method Security: analysis

## Scope
This job integrates Spring Security Method Security with centralized PBAC owned by `madbyf-auth`. The provider job is
in `madbyf-auth`; each resource service gets a thin PEP adapter job (`0119-pbac-enforcement`) that only enforces
decisions returned by `madbyf-auth`. No policy tables, policy definitions, evaluators or role hierarchies will be
added outside `madbyf-auth`.

The current work builds on local branch `feature/0118-axon-framework`, which introduced the shared `@Policy`
annotation and Axon audit metadata support (including `policyId`/`policyDecisionId` request attributes). That branch
has not yet been pushed or merged because this environment has no GitHub SSH key.

## Current repository state
Inspected `madbyf-auth`, `madbyf-asset`, the other resource services, `madbyf-ai` standards/examples, and the root
system composition:

- `madbyf-auth` currently contains only the authorization-server security configuration (`SecurityConfig`,
  `AuthorizationConfig`), WebAuthn properties, the 0118 `shared`/`axon`/`config` modules, and tests. It has **no**
  `policy` module, no policy aggregates/events/views, no evaluator, no policy tables/migrations, no role or
  permission implementation, no user/profile/group domain implementation, and no authorization decision service.
- Resource services currently have stateless OAuth2 resource-server configuration against the auth issuer/JWKS,
  `MadbyfPrincipal` claim mapping (`userId`, `accountId`, `tenantId`), local JSON 401/403 handlers, and the thin
  `@Policy` annotation from 0118. They have **no** PBAC tables, evaluator, policy administration API, service-to-service
  OAuth2 client, or internal decision client.
- Every Spring service POM already has `spring-boot-starter-grpc-server`, `spring-boot-starter-grpc-client`,
  `grpc-*-test`, and the `protobuf-maven-plugin`. No `.proto` contract or generated gRPC service exists yet.
- `madbyf-auth` transitively has `spring-security-oauth2-client` and `spring-security-oauth2-resource-server` through
  its authorization-server/oauth2-client starters. Resource services have OAuth2 resource-server but not the OAuth2
  client starter on their compile classpath.
- Spring Boot 4.1.3 / Spring Security 7.1.3 / Spring gRPC 1.1.2 provide:
  - `AuthorizationManager<MethodInvocation>` and `AuthorizationManagerBeforeMethodInterceptor` /
    `AuthorizationAdvisor` for native method security;
  - `GrpcSecurity`, `AuthenticationProcessInterceptor`, `OAuth2ResourceServerConfigurer`,
    `BearerTokenAuthenticationExtractor`, and `RequestMapperConfigurer` for secured gRPC servers;
  - gRPC client bearer/client-credentials interceptors and `GrpcClientProperties` channel configuration.
- The central standards describe four policy aggregates (`PolicyInfoAggregate`, `PolicySettingsAggregate`,
  `RoleAggregate`, `PermissionAggregate`), separate role/permission and subject/role relationships, security-critical
  views using subscribing processors and shadow tables, fail-closed hierarchy evaluation with `ALLOW`, `DENY`,
  `ALLOW_IF_OWNER`, role/permission as one input, and `@Policy` enforcement. They reference a `policy` module and
  `policyCheck` bean that are not implemented in the repository yet.

## Key findings and risks
1. **No existing PBAC evaluator exists.** Implementing only the method-security adapter and gRPC boundary would leave
   no authoritative decision source. The provider job must implement the central policy module, evaluator, views,
   admin/governance API, decision audit, and gRPC decision service in `madbyf-auth`; otherwise enforcement cannot be
   tested against real decisions.
2. **No service-to-service auth architecture exists yet.** The OAuth2 authorization server has no production
   `RegisteredClientRepository` for service clients and resource services have no OAuth2 client credentials
   configuration. We need to establish service identity with OAuth2 client-credentials tokens (coarse scope
   `policy.evaluate`) plus delegated end-user bearer token validation at auth. The user token must be validated
   independently by auth, and identity/tenant fields in the request must be derived from validated tokens rather
   than trusted from the caller.
3. **No gRPC contract exists.** The gRPC starters are present in every service, but there is no proto or generated
   stub. We will define a provider-owned versioned proto contract under `madbyf-auth` and pin it in consumers.
4. **No group/user/profile domain exists.** `madbyf-auth` service metadata says it owns users, groups and policies,
   but no user/group/profile module or views are implemented. Group-scope policy settings and profile role
   assignments need a trusted membership source; evaluator ports must fail closed until that source is present.
   This job should not invent a parallel user/group store in resource services; either add only the policy policy
   assignment views and accept verified subject/group context from auth-owned data when available, or add the
   minimal auth-owned membership view if the owner wants group-scope evaluation active now.
5. **Existing `@Policy` annotation is too minimal.** It is method-target only, has only `value()`, and has no
   resource/attribute extraction or class-level precedence rules. It must be extended without putting policy
   evaluation logic or SpEL into the annotation.
6. **Existing security configs are protected.** `pom.xml`, `application*.yaml`, migrations, and `config/*Security*`
   are protected in the service repos. The job will propose complete files under each service's
   `agent/workspace/<job-id>/proposed/` and not edit protected paths directly.
7. **Existing 0118 proposals are pending.** `madbyf-auth` and the resource services still have 0118 proposals for
   `application-axon.yaml`, Axon tables and audit-history tables; the policy migrations must be numbered and
   proposed consistently with those files.
8. **Audit and observability integration.** The central auth service must write policy decision audit records with
   requesting service, profile/user/account identity, tenant, policy id, resource id, decision, timestamp,
   correlation id and decision id, without exposing internal conditions or policy settings. Resource services should
   attach `policyId` and `policyDecisionId` to request attributes so the existing 0118 Axon metadata builder stamps
   them on events, while not caching decisions or exposing policy internals.
9. **Error behavior.** Authentication failures must remain 401; missing scopes, DENY, Indeterminate, timeout,
   unavailable auth service, invalid response and missing policy must all fail closed with 403 (or internal gRPC
   failure) and standardized problem responses.

## Proposed architectural direction
- Add `policy` as a normal CQS module in `madbyf-auth` with four aggregate families plus separate assignment
  aggregates, security-critical views, evaluator and policy administration API.
- Add a provider-owned `AuthorizationDecisionService/Evaluate` gRPC service in `madbyf-auth` using the existing gRPC
  starters, secured by Spring gRPC's OAuth2 resource-server support. The request carries the policy id, resource id,
  selected context attributes, correlation id and the delegated user bearer token; identity/tenant/scopes are
  validated/derived at auth from the tokens, not trusted from request fields.
- Resource services get a thin PEP in `config/authorization` and shared contract types in `shared/security`:
  `@Policy` annotation, parameter resource/attribute annotations, `PolicyAuthorizationManager` registered as a
  Spring Security `AuthorizationAdvisor` ordered after `@PreAuthorize`, and a gRPC client with OAuth2 client
  credentials and fail-closed response mapping. In `madbyf-auth` the same PEP calls a local `PolicyDecisionClient`
  implementation backed by the evaluator, so both auth and resource services use one unified method-security path.
- Keep `@PreAuthorize` independently registered and enforceable; both annotations must pass when both exist.
  `@Policy` is for business policy ids only; no SpEL and no database-driven PBAC in SpEL.
- Add strongly validated `madbyf.security.authorization.*` properties with fail-closed startup validation; no
  policy data in YAML and no decision cache.
- Add central audit persistence/logging in `madbyf-auth` and decision id propagation to existing Axon audit metadata.
- Roll out the PEP adapter to all 10 resource services, each with pinned proto contract, protected-file proposals,
  unit/slice tests, and no local PBAC tables or evaluator duplication.
