# 0120 User and common modules: analysis

## Scope
Implement the `common` and `user` modules in `madbyf-auth` with module/package structure created via
`scripts/module.sh`.

- `common`: independent shared aggregates `UsernameAggregate`, `ContactAggregate`, `AddressAggregate`,
  `GeographicalUnitAggregate`, their ownership links and verification states, command/query side, endpoints at
  `/api/{version}/username`, `/api/{version}/contact`, `/api/{version}/address`, `/api/{version}/geographical-unit`.
- `user`: security-critical `AccountAggregate` and business `ProfileAggregate` (aggregate id = `userId`), plus
  `UserRegistrationSaga` and process-tracking `UserRegistrationAggregate`; command/query side and endpoints under
  `/api/{version}/user/account`, `/api/{version}/user/profile`, `/api/{version}/user/registration`.
- Group module is deferred to another job; `OwnerType.GROUP` remains supported in shared ownership links.

## Current state
- `madbyf-auth` has 0118 technical `shared`/`axon`/`config` modules, security configuration, and no feature
  modules/aggregates/read models.
- No existing user/common implementation exists; central examples are drafts and use a draft `account` package.
- Tests must run without Vault/Postgres; projection tests use mocked repositories and aggregate/saga tests use Axon
  fixtures. Migrations are protected and will be proposed under `agent/workspace/0120-user-common-modules/proposed/`.
- Existing `SecurityConfigTest` is a `@WebMvcTest` that scans all controllers; new controllers use optional
  dependency injection (default constructor + `@Autowired(required = false)`/one-arg constructor) so the existing
  slice test remains green.

## Decisions
- Parent aggregates own one default child reference per applicable child type; default changes are parent commands.
- Shared child aggregates store canonical value/id, ownership links referencing parent, and per-link verification
  state. Contacts may have multiple owner links; phones normalize to `+countrycode...`; username and address keys
  are natural unique aggregate ids.
- Accounts require at least one owned username, contact and address (enforced by command-side validation/registration
  saga and parent invariants) and defaults reference owned verified entries.
- `GeographicalUnitAggregate` has verification state; only verified units may be used by addresses.
- Registration flow: create account -> create profile -> mark default profile -> reserve username -> assign username
  -> add/verify contact -> add/verify address -> complete. `UserRegistrationAggregate` tracks one completed step per
  `CompleteStep` command; `FailStep` terminates the process/saga immediately when a failure is found.
- API paths are singular and at API version root for common aggregates, under `/user` for user module endpoints.
