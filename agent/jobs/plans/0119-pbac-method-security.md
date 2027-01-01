# 0119 Centralized PBAC and unified Spring Method Security: plan (revision 1)

## Goal
Implement centralized PBAC in `madbyf-auth` as the single policy authority and expose a secure internal authorization
decision interface. Integrate a thin PEP adapter with native Spring Security Method Security in all 11 Spring
services so `@Policy("...")` delegates authoritative decisions to `madbyf-auth` while `@PreAuthorize` remains fully
supported for authentication/coarse-grained checks.

This plan covers the provider job in `madbyf-auth` and the consumer rollout job `0119-pbac-enforcement` in
`asset`, `estate`, `finance`, `health`, `inventory`, `marketing`, `search`, `sis`, `storage` and `synapse`.
Implementation waits for `Status: approved` in `agent/jobs/plan-feedback/0119-pbac-method-security.md` and the
corresponding consumer feedback files.

## Analysis summary
- `madbyf-auth` has no existing `policy` module, PBAC aggregates, security views, evaluator, policy tables, role or
  permission management, group/user/profile domain, service-to-service OAuth2 clients, or internal decision interface.
- Resource services have only OAuth2 resource-server setup, `MadbyfPrincipal` and the minimal 0118 `@Policy`
  annotation; they have no local PBAC and must not get one.
- All service POMs already include Spring gRPC server/client starters, test starters and the protobuf plugin; auth
  already has OAuth2 client and resource-server classes transitively. Resource services need the OAuth2 client
  starter proposed in their POM for client-credentials service tokens.
- Spring Security 7.1.3 supports custom `AuthorizationManager<MethodInvocation>` and
  `AuthorizationManagerBeforeMethodInterceptor`/`AuthorizationAdvisor`; native `@PreAuthorize` stays enabled through
  `@EnableMethodSecurity`.
- Existing protected paths (`pom.xml`, `application*.yaml`, migrations, `**/config/*Security*`) will be changed only
  via complete proposed files under `agent/workspace/0119-pbac-method-security/proposed/` in auth and
  `agent/workspace/0119-pbac-enforcement/proposed/` in consumers.
- This job depends on local branch `feature/0118-axon-framework` (the `@Policy` annotation, audit metadata builder and
  proposal migrations V1/V2). Branch `feature/0119-pbac-method-security` is based on it in auth; consumer branches
  `feature/0119-pbac-enforcement` are likewise based on their `feature/0118-axon-framework` branches.

## Architectural decisions proposed
1. **Single PBAC authority:** all policy aggregates, events, projections, tables, rule evaluation, hierarchy,
   ownership, tenant restrictions, role/permission resolution and decision auditing live in `madbyf-auth`'s `policy`
   module. Consumers hold only a thin PEP and no policy data/evaluator.
2. **Unified method security:** `@Policy` is handled by `PolicyAuthorizationManager` registered as a
   `MethodInterceptor`/`AuthorizationAdvisor` using native Spring Security method security. `@PreAuthorize` remains
   enabled and independent; both must pass when both are present. Policy interceptor runs after `PreAuthorize` so
   authentication/scope rejection does not incur a remote call. Only `ALLOW` returns `AuthorizationDecision(true)`;
   `DENY`, `INDETERMINATE`, missing policy, timeout, transport failure, invalid response and local scope failure all
   deny execution. No decision caching is added.
3. **Annotation API (no SpEL):** extend `@Policy`:
   - `String value()` required; runtime; `{METHOD, TYPE}`; method-level overrides class-level; no multiple values on
     one method.
   - optional `String[] scopes() default {}` for local coarse OAuth2 scope enforcement; business policy remains in
     auth DB and must never be duplicated in `@PreAuthorize` or SpEL.
   - `@PolicyResource` on one method parameter marks the resource identifier (default logical key `resourceId`).
   - `@PolicyAttribute("key")` on selected method parameters marks explicitly selected evaluation context values.
   - A resolver extracts values by reflection/parameter annotations only; no expression language, no whole request
     bodies or secrets, sanitized/capped payloads.
   - Startup validator rejects private/static/final `@Policy` methods, final declaring classes and unproxyable
     targets; `@EnableMethodSecurity(proxyTargetClass = true)` and documentation cover no self-invocation.
4. **Central decision interface (gRPC):** provider-owned proto `madbyf.auth.authorization.v1.AuthorizationDecisionService`
   with `Evaluate(AuthorizationDecisionRequest) returns (AuthorizationDecisionResponse)`. Request fields: policy id,
   resource id, selected context attributes, correlation id, delegated user bearer token, requesting service id.
   Auth derives/validates user/profile/account/tenant/scopes from the validated user JWT; request identity fields are
   not trusted for authorization. Service-to-service identity is an OAuth2 client-credentials token with
   `SCOPE_policy.evaluate`; only registered services whose identity matches the policy's owning service may evaluate
   that policy. Auth validates the delegated user token signature/issuer/expiry/audience against the requesting
   service and rejects missing/invalid/spoofed tokens. The response contains only decision (`ALLOW`/`DENY`/
   `INDETERMINATE`), policy id, decision id and stable reason code; no policy settings/conditions.
5. **Auth-side decision path:** `PolicyAuthorizationManager` depends on a `PolicyDecisionClient` interface in
   `shared/security`. In `madbyf-auth` a local implementation calls `PolicyEvaluator` in-process; in resource
   services a gRPC implementation calls the auth decision service. This keeps one native enforcement integration
   everywhere without self-gRPC in auth.
6. **Central evaluator:** `PolicyEvaluator` reads only security-critical views:
   - `PolicyInfoView` (policy definition, owning service, resource/action, required permission key, supported
     effects/scope types, setting catalogue/configurable levels);
   - `PolicySettingsView` (scoped effect and `allowNextLevel` delegation revision);
   - `RoleView`, `PermissionView`, `RolePermissionGrantView`, `SubjectRoleAssignmentView` (profile-specific roles);
   - fail-closed subject/group/tenant/resource-context ports for ownership/group membership.
   Evaluation order: validate service identity and user token -> load active policy definition -> verify active
   role/permission match (role match alone never grants) -> verify tenant consistency -> evaluate hierarchy from
   system default through permitted delegated group/owner scopes; terminal `DENY`; satisfied `ALLOW` or
   `ALLOW_IF_OWNER` (trusted owner id equals active profile `userId`, never client boolean) grants; otherwise continue
   only when `allowNextLevel` and definition permits scope; if no level grants, deny. Missing definition/default,
   stale/unavailable security view, invalid ownership context or evaluator exception yields `DENY`/`INDETERMINATE`
   (fail-closed). No fallback implicit allow.
7. **Policy domain:** normal CQS module `policy` in auth with:
   - `PolicyInfoAggregate` (id `policyId`, creation `ALWAYS`, Create/UpdateDefinition/Retire, events).
   - `PolicySettingsAggregate` (deterministic id from policyId+settingKey+scopeType+scopeId, creation
     `CREATE_IF_MISSING`, SetDefault/SetGroupSetting/SetOwnerSetting/RemoveOverride/SetDelegation; state keeps
     effect and `allowNextLevel`; scope authority and parent delegation checked through security views/domain service,
     never client-supplied authority).
   - `RoleAggregate` (id stable role id, creation `ALWAYS`, Create/Update/Retire).
   - `PermissionAggregate` (id canonical permission key, creation `CREATE_IF_MISSING` with state checks,
     Create/Update/Retire).
   - `RolePermissionGrantAggregate` (deterministic grant id roleId+permissionId, `CREATE_IF_MISSING` idempotent
     grant/revoke; separate relationship).
   - `SubjectRoleAssignmentAggregate` (deterministic assignment id subjectType+subjectId+roleId, `CREATE_IF_MISSING`
     idempotent assign/revoke; subjectType PROFILE for active profile `userId`, GROUP for group id).
   All command handlers enforce state checks, structured warn rejection logs, idempotency/retry declarations and
   deterministic rejection codes.
8. **Security-critical views:** subscribing Axon processor processing group `policy-security-views`, shadow-table
   pattern for rebuilds (never reset in place), idempotent projections; projection failure fails the command and
   authorization fails closed while view is unavailable/stale. `application-axon.yaml` proposal adds subscribing
   processor config. JPA entities extend `AuditedEntity` and have only standard audit columns.
9. **Administration/governance API:** versioned `/api/{version}/policy/...` controllers for policy info, settings,
   roles, permissions, assignments and decision-audit reads, protected by `@Policy` management policies plus
   superuser bootstrap guard as approved (see open question). No public decision endpoint; no policy internals in
   ordinary responses.
10. **Audit:** `PolicyDecisionAuditEntity` + `PolicyDecisionAuditRepository` + `PolicyDecisionAuditService` persist
    requesting service, policy id, resource id, active profile `userId`, optional account id, tenant id, decision,
    decision id, correlation id, timestamp; no internal conditions/settings/tokens. Structured Log4j log entry with
    same correlation fields. Resource PEP sets request attributes `madbyf.audit.policyId` / `policyDecisionId` for the
    0118 metadata builder after an allowed decision; no AOP side channel.
11. **Configuration integrity:** strongly typed `@Validated @ConfigurationProperties("madbyf.security.authorization")`
    properties (enabled/fail-closed/audit-enabled, scope-enforcement, remote target, connect-timeout,
    response-timeout, service-client registration name, correlation metadata keys). `fail-closed=false`, missing/invalid
    timeouts, missing auth target in remote services and disabled scope enforcement when annotated scopes exist are
    rejected at startup; `enabled=false` rejected in production unless no `@Policy` beans exist (or owner chooses
    strict always-on). No YAML policy data, no disable/bypass flags, no runtime mutation endpoint.
12. **Error contract:** local method-security denials map to JSON `application/problem+json` 403 with stable code
    (`SCOPE_REQUIRED`, `POLICY_DENIED`, `POLICY_INDETERMINATE`, `AUTHORIZATION_UNAVAILABLE`); missing/invalid token
    remains 401 from existing resource-server filter chain; gRPC auth failures map to `UNAUTHENTICATED`/
    `PERMISSION_DENIED`, evaluator/transport errors to fail-closed `UNAVAILABLE`/`INTERNAL`; no login redirects in
    resource servers.
13. **Performance/reliability:** gRPC call deadlines from properties, managed Netty channel from Spring gRPC,
    no retry after timeout unless idempotent and bounded (recommend no blind retry; fail closed), correlation ID in
    gRPC metadata, Micrometer observation/metrics via existing Boot gRPC observation, structured error logs; no
    Redis/cache dependency.

## File plan: `madbyf-auth` (provider + local PEP)
| Action (ADD/MODIFY/DELETE/PROPOSE) | Path | Why |
|---|---|---|
| MODIFY | `src/main/java/com/madbyf/auth/shared/security/Policy.java` | Extend annotation targets/attributes, precedence documented and remove TODO about unimplemented evaluation. |
| ADD | `src/main/java/com/madbyf/auth/shared/security/PolicyResource.java` | Parameter annotation selecting resource identifier, no SpEL. |
| ADD | `src/main/java/com/madbyf/auth/shared/security/PolicyAttribute.java` | Parameter annotation selecting evaluation context attributes. |
| ADD | `src/main/java/com/madbyf/auth/shared/security/PolicyDecision.java` | ALLOW/DENY/INDETERMINATE decision enum shared contract, no evaluation logic. |
| ADD | `src/main/java/com/madbyf/auth/shared/security/PolicyEvaluationRequest.java` | Immutable request DTO contract. |
| ADD | `src/main/java/com/madbyf/auth/shared/security/PolicyEvaluationResult.java` | Decision response DTO with policy id, decision id, reason code only. |
| ADD | `src/main/java/com/madbyf/auth/shared/security/PolicyDecisionClient.java` | PEP-to-PDP interface (local in auth, remote in consumers). |
| ADD | `src/main/proto/madbyf/auth/authorization/v1/authorization_decision.proto` | Provider-owned versioned gRPC contract. |
| ADD | `agent/contracts/authorization-decision-v1.md` | Provider contract documentation/version pin. |
| ADD | `src/main/java/com/madbyf/auth/config/authorization/package-info.java` | `module.sh add-package config authorization`. |
| ADD | `src/main/java/com/madbyf/auth/config/authorization/AuthorizationProperties.java` | `@Validated` `madbyf.security.authorization` properties. |
| ADD | `src/main/java/com/madbyf/auth/config/authorization/PolicyAuthorizationManager.java` | Native Spring Security `AuthorizationManager<MethodInvocation>` PEP: annotation, identity, scope, resource extraction, client call, fail-closed mapping. |
| ADD | `src/main/java/com/madbyf/auth/config/authorization/PolicyAnnotationResolver.java` | Class/method precedence and resource/attribute extraction. |
| ADD | `src/main/java/com/madbyf/auth/config/authorization/PolicyPointcut.java` | Pointcut matching `@Policy` at type/method. |
| ADD | `src/main/java/com/madbyf/auth/config/authorization/PolicyMethodSecurityConfiguration.java` | `@EnableMethodSecurity(proxyTargetClass = true)`, policy advisor ordering after `@PreAuthorize`, beans. |
| ADD | `src/main/java/com/madbyf/auth/config/authorization/PolicyMethodSecurityValidator.java` | Startup validation of proxyability and security properties. |
| ADD | `src/main/java/com/madbyf/auth/config/authorization/AuthGrpcSecurityConfiguration.java` | Spring gRPC security chain requiring service token `SCOPE_policy.evaluate` for decision service; validates delegated token. |
| ADD | `src/main/java/com/madbyf/auth/config/authorization/ServiceClientConfiguration.java` | Auth-owned registered service client repository/config for client_credentials service clients (conditional on missing bean; properties/Vault placeholders). |
| ADD | `src/main/java/com/madbyf/auth/policy/package-info.java` | `module.sh new policy --type cqs`. |
| ADD | `src/main/java/com/madbyf/auth/policy/command/api/command/*.java` | `PolicyInfoCommand`, `PolicySettingsCommand`, `RoleCommand`, `PermissionCommand`, `RolePermissionGrantCommand`, `SubjectRoleAssignmentCommand`. |
| ADD | `src/main/java/com/madbyf/auth/policy/command/api/controller/*.java` | Versioned policy/role/permission/settings/assignment governance controllers with `@Policy`/bootstrap guard. |
| ADD | `src/main/java/com/madbyf/auth/policy/command/api/dto/*.java` | Validation DTO requests/responses; no policy internals leakage. |
| ADD | `src/main/java/com/madbyf/auth/policy/command/domain/aggregate/*.java` | Four policy aggregates plus separate role-permission and subject-role assignment aggregates. |
| ADD | `src/main/java/com/madbyf/auth/policy/command/domain/event/*.java` | Past-tense events for all aggregates, public state only. |
| ADD | `src/main/java/com/madbyf/auth/policy/command/domain/exception/*.java` | Deterministic rejection exceptions/codes. |
| ADD | `src/main/java/com/madbyf/auth/policy/command/domain/service/PolicySettingsAuthorityService.java` | Enforces setting scope authority/delegation/config constraints before command dispatch. |
| ADD | `src/main/java/com/madbyf/auth/policy/query/model/*.java` | `PolicyInfoView`, `PolicySettingsView`, `RoleView`, `PermissionView`, `RolePermissionGrantView`, `SubjectRoleAssignmentView` (+ group membership view if approved). |
| ADD | `src/main/java/com/madbyf/auth/policy/query/repository/*.java` | Spring Data repositories for security views. |
| ADD | `src/main/java/com/madbyf/auth/policy/query/projection/*` | Security-critical subscribing projections + shadow table rebuild support, idempotent handlers, projection tests. |
| ADD | `src/main/java/com/madbyf/auth/policy/query/api/controller/*.java` | Read-only governance queries for policy/role/permission/settings/assignment and decision audit. |
| ADD | `src/main/java/com/madbyf/auth/policy/query/api/query/*.java`, `dto/*.java`, `exception_handler/*.java` | Query contracts, scoped DTOs and problem+json mapping. |
| ADD | `src/main/java/com/madbyf/auth/policy/query/service/PolicySecurityViewRebuildService.java` | Shadow-table rebuild/swap and freshness checks used by fail-closed evaluator. |
| ADD | `src/main/java/com/madbyf/auth/policy/evaluation/*.java` | `PolicyEvaluator`, `PolicyEvaluationService`, effect/scope/reason types, tenant/ownership checks, group/owner resolver ports. |
| ADD | `src/main/java/com/madbyf/auth/policy/evaluation/LocalPolicyDecisionClient.java` | Local `PolicyDecisionClient` for auth's own PEP, calls evaluator in-process. |
| ADD | `src/main/java/com/madbyf/auth/policy/audit/*.java` | `PolicyDecisionAuditEntity`, repository, service, structured Log4j audit writer. |
| ADD | `src/main/java/com/madbyf/auth/policy/integration/grpc/*.java` | `AuthorizationDecisionGrpcService`, request/response mapper, service/delegated token verification helpers, metadata keys. |
| ADD | `src/test/java/com/madbyf/auth/policy/...` | Aggregate fixtures, projection/rebuild tests, evaluator tests, gRPC service/auth/token tests, audit tests, admin controller slice tests, local PEP tests. |
| ADD | `src/test/java/com/madbyf/auth/config/authorization/...` | Annotation precedence/resource/attribute extraction, ALLOW/DENY/INDETERMINATE/timeout/invalid response, `@PreAuthorize` combined, proxy validator tests. |
| ADD | `src/test/resources/endpoints.lock` | Lock new versioned admin/query endpoints. |
| PROPOSE | `src/main/resources/application-security-auth.yaml` | Add auth-owned policy decision properties, service client registration placeholders, gRPC server security settings (prompt for any required Vault secret placeholders). |
| PROPOSE | `src/main/resources/application-axon.yaml` | Add `policy-security-views` subscribing processor settings (coordinated with pending 0118 proposal). |
| PROPOSE | `src/main/resources/db/migration/views/V3__policy_tables.sql` | Policy views/shadow tables, role/permission/assignment tables, policy decision audit table, indexes; coordinated with pending 0118 V1/V2 proposals. |
| PROPOSE | `src/main/resources/db/migration/views/V4__policy_bootstrap.sql` (if owner approves seed) | Bootstrapped system policy definitions/settings and superuser role/permission data if approved; no policy rules in YAML. |
| ADD | `agent/jobs/analysis/0119-pbac-method-security.md`, `agent/jobs/plans/0119-pbac-method-security.md` | This analysis and plan. |
| MODIFY | `agent/jobs/lists/0001-setup.md` | Record 0119 planned/implemented status. |

## Consumer rollout (`0119-pbac-enforcement`) across 10 resource services
Each of `asset`, `estate`, `finance`, `health`, `inventory`, `marketing`, `search`, `sis`, `storage`, `synapse`
gets its own job artifacts and branch, with the same thin adapter and no policy tables/evaluator:
- `shared/security`: updated `Policy` + `PolicyResource`/`PolicyAttribute`, `PolicyDecision`, request/result DTOs,
  `PolicyDecisionClient` interface (service package replaced).
- `src/main/proto/madbyf/auth/authorization/v1/authorization_decision.proto`: pinned provider contract copy with version
  header; no other proto logic duplicated.
- `config/authorization`: `AuthorizationProperties`, `PolicyAuthorizationManager`, `PolicyAnnotationResolver`,
  `PolicyPointcut`, `PolicyMethodSecurityConfiguration` (order after `@PreAuthorize`, `proxyTargetClass=true`),
  `PolicyMethodSecurityValidator`, `GrpcPolicyDecisionClient` (Spring gRPC managed channel, per-call deadline,
  OAuth2 client-credentials service token + delegated user token metadata + correlation id, fail-closed mapping),
  `ServiceTokenProvider`/gRPC client interceptors, `PolicyExceptionHandler` problem+json 401/403 mapping.
- Tests mirror adapter acceptance checks: annotation recognition/precedence, resource/context extraction, identity
  propagation, ALLOW permits, DENY/INDETERMINATE/timeout/invalid response/missing policy deny, local scope failure,
  `@PreAuthorize` combined both ways, gRPC metadata/token propagation with in-process fake server, controller slice
  error JSON and proxy validator.
- Protected-file proposals per service under `agent/workspace/0119-pbac-enforcement/proposed/`:
  - `pom.xml`: add `spring-boot-starter-security-oauth2-client` for OAuth2 client credentials (PROPOSE).
  - `application-security-resource.yaml`: add `madbyf.security.authorization.*` fail-closed settings, remote gRPC
    target/timeouts, OAuth2 client registration/provider with Vault placeholders; no policy rules or bypass flags.
  - `application-axon.yaml` only if audit/processor changes are needed (not expected for resource PEP).
- Auth provider contract version and any configuration keys are documented in `agent/records`/`agent/contracts`.

## Tests (acceptance checks)
### madbyf-auth provider
- [ ] Given a valid policy definition/settings/role-permission/assignment, when the evaluator runs, then `ALLOW`
      returns only when all preconditions and hierarchy grant match.
- [ ] Given missing/retired policy or missing system default, when evaluated, then result is `DENY`/fail-closed.
- [ ] Given `DENY` at system or lower level, when evaluated, then access is denied terminally.
- [ ] Given `ALLOW_IF_OWNER`, when resource owner id equals active profile `userId` from validated token, then allow;
      when missing/mismatch or client supplies `isOwner=true`, then deny/fail closed.
- [ ] Given delegation disabled, missing lower-level setting, or failed conditional effect, when evaluated, then no
      implicit allow; delegated fallthrough obeys `allowNextLevel` and PolicyInfo permits scope.
- [ ] Given role/permission match but policy setting denies or conditional fails, when evaluated, then deny; role
      match alone never grants.
- [ ] Given profile-specific roles, accountId differs from userId, or another tenant, when evaluated, then active
      profile `userId` is used and tenant mismatch denies; client headers/fields cannot override identity/tenant.
- [ ] Given missing/invalid delegated user token, service token with wrong scope/unknown service, or service trying
      to evaluate another service's policy, when calling gRPC, then request rejected and audited without allow.
- [ ] Given valid service token + valid delegated user token, when calling decision interface, then response carries
      only decision/policy id/decision id/reason code and audit record has requesting service, identity, tenant,
      policy, resource, decision, timestamp, correlation id.
- [ ] Given missing policy, evaluator exception, unavailable/stale security view, timeout, malformed response, then
      enforcement returns deny and audit records failure outcome.
- [ ] Aggregate fixture tests cover creation policies, duplicate creation, state transitions, rejection codes,
      deterministic settings/assignment ids, scope authority/delegation rules, and rejection logs.
- [ ] Projection tests verify subscribing/shadow rebuild determinism and fail-closed stale-view behavior.
- [ ] PEP tests verify `@Policy` class/method precedence, resource/attribute extraction, local scope check, ALLOW/
      DENY/INDETERMINATE, timeout/transport/invalid response fail closed, `@PreAuthorize` combined both directions,
      proxyability validator rejects non-public/final/static methods/classes, and no self-bypass documented.
- [ ] Admin controller `@WebMvcTest` verifies `@Policy`, scope guard/bootstrap, stable problem+json 403 errors and
      decision audit query scoping; `/v3/api-docs` contract tests as available.
### Resource services
- [ ] All adapter cases above pass in each service using fake `PolicyDecisionClient`/in-process gRPC server; no
      policy table or evaluator code exists in resource service modules.
- [ ] gRPC client test verifies service credential scope `policy.evaluate`, delegated user bearer token metadata,
      correlation id, timeout deadline and fail-closed mapping of auth errors/statuses.
- [ ] Controller slice test verifies missing token 401 JSON, missing scope/DENY/INDETERMINATE/timeout 403 JSON
      `problem+json`, `@PreAuthorize` + `@Policy` both pass/deny combinations, no login redirect.
- [ ] Central policy assignment change integration test (in auth/in-process or system test): after changing role/
      permission/policy settings, subsequent decision changes immediately with no stale decision cache.
### Cross-service/system
- [ ] In-process provider-consumer gRPC integration in auth tests and consumer client tests; system tests only if
      real auth/resource stack and Vault/Postgres are available per testing skill.

## Out of scope
- Moving any policy logic into resource services or creating policy tables/evaluators there.
- Creating a new microservice or shared runtime module; shared code remains service-local contract examples/copies.
- Redis/Caffeine decision caching or policy database in JWT claims.
- Policy administration for user/profile/group domain beyond policy settings/assignments; no rework of unrelated
  modules or protected security configs outside proposals.
- Editing `madbyf-ai`; changes to it are PROPOSE-only in a separate central-repo job if ever needed.
- Implementing full user/profile/group registration/authentication modules if absent (see open questions).

## Open questions
1. **PBAC core scope:** There is no existing policy module/evaluator/role/permission/group implementation in
   `madbyf-auth`. Confirm this job implements the central `policy` module, evaluator, security views, audit and gRPC
   decision service as described (recommended), or split into prerequisite provider jobs before the PEP job.
2. **Policy id format:** Existing 0118/standards examples use colon ids (`account:read`, `audit:read`,
   `axon:replay`), task examples use dot (`account.read`, `estate.property.read`). Confirm accepting both stable
   formats with exact string matching (recommended; new business policies use dot; no parsing by PEP), or normalize
   all to dot and migrate existing annotations.
3. **Service-to-service auth:** Confirm OAuth2 client-credentials service token (`policy.evaluate` scope) plus
   forwarded validated user bearer token over gRPC metadata, with auth validating both and deriving identity/tenant/
   scopes only from tokens. Confirm adding `spring-boot-starter-security-oauth2-client` to resource-service POM
   proposals and service client registration configuration/Vault placeholders in auth. Alternative would be mTLS or
   another approved mechanism.
4. **Proto contract distribution:** No provider contract artifact build exists. Confirm provider-owned proto in
   `madbyf-auth` plus pinned copies in each consumer `src/main/proto` with version header (recommended), or approve a
   versioned contract artifact mechanism/new module.
5. **Group membership/ownership source:** No user/profile/group module/data exists in auth yet. Confirm whether this
   job adds a minimal auth-owned subject/group membership view (and which events/source) for group-scope settings, or
   defers group-scope evaluation with fail-closed ports while implementing system/owner/profile role evaluation now.
   For `ALLOW_IF_OWNER`, confirm resource services may send trusted resource owner id/context derived server-side for
   their resources, with auth validating service identity/user token/tenant and never accepting client-supplied
   `isOwner`.
6. **Annotation context API:** Confirm `@Policy(value, scopes=...)` plus `@PolicyResource`/`@PolicyAttribute`
   parameter annotations (no SpEL), and method-level overriding class-level. Should `scopes()` be on `@Policy`, or
   should required scopes come only from central policy definitions and existing `@PreAuthorize`?
7. **Bootstrap admin policies:** How should initial `policy.*`/role/permission management authority and system
   defaults be bootstrapped? Recommend versioned Flyway seed migration for built-in policy definitions/system
   defaults/SUPERUSER role/permission (database policy store, not YAML) plus `@PreAuthorize("hasRole('SUPERUSER')")`
   bootstrap guard where necessary; or keep admin endpoints SUPERUSER-guarded only for this job.
8. **Audit storage/retention:** Confirm persisted `policy_decision_audit` table in auth plus structured log; define
   retention/pruning ownership in a later job? Recommended persist now, no sensitive details.
9. **Migration numbering:** Pending 0118 proposals define `V1__axon_tables.sql` and `V2__audit_history.sql`. Confirm
   this job proposes policy tables as `V3__policy_tables.sql` (and optional `V4__policy_bootstrap.sql`) in the
   existing `views` schema, coordinated with 0118 application.
10. **0118 dependency:** Confirm this job may build on local `feature/0118-axon-framework` and pair with it, or wait
    for 0118 merge before applying 0119 proposals.
11. **Auth admin error behavior:** Auth is an authorization server with browser form-login/security redirects.
    Confirm `@Policy`/admin API errors in auth should return JSON `problem+json` 403/401 for API endpoints while
    preserving existing browser login redirects for authserver endpoints (recommended), or change auth-wide error
    handling.
