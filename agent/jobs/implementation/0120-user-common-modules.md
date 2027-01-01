# 0120 User and common modules: implementation

## Done
- Created `common` and `user` modules and package trees with `scripts/module.sh`.
- `common`: `UsernameAggregate`, `ContactAggregate`, `AddressAggregate`, `GeographicalUnitAggregate` with ownership
  links, per-owner verification states, multiple-owner contacts/links, phone `+countrycode` normalization,
  geographic verification state and address-key normalization; commands/events, views/repositories, replayable
  projections, query services/DTOs, controllers at `/api/{version}/username`, `/contact`, `/address`,
  `/geographical-unit`; `OwnerType.GROUP` reserved for the future group module.
- `user`: security-critical `AccountAggregate` (default child references, lifecycle, linked child/ref checks) and
  business `ProfileAggregate` (id = external `userId`), views/repositories/projections/query services/controllers at
  `/api/{version}/user/account`, `/user/profile`, `/user/registration`; `UserRegistrationSaga` and
  `UserRegistrationAggregate` tracking one completed step per command and terminating on `FailStep`.
- Registration flow: account -> profile -> default profile -> reserve username -> assign username -> contact
  verification -> address verification.
- Proposed migration under `agent/workspace/0120-user-common-modules/proposed/` for all views; endpoint lock added
  for the singular versioned routes.

## Differences from the plan
- Group aggregate/controllers deferred as directed; owner type GROUP remains in the shared model.
- Contact/OwnerType types are exposed through `common` named event interface to keep Modulith boundaries valid;
  `OwnerType` moved to `common.command.domain.event` while events remain the public contract.
- Existing `SecurityConfigTest` kept green via optional controller field injection/default constructors.

## Not done or not tested
- Full `mvn verify` with real Postgres/Vault not run; `AuthApplicationTests` needs Postgres/Vault and fails in this
  environment (Flyway connection refused) as before. All new unit/fixture/projection/slice tests and module
  verification pass with `-Dprotobuf.skip=true`.
- Migration is a PROPOSE file under agent workspace pending owner application.
