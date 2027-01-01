# 0120 User and common modules: plan (revision 1)

## Goal
Implement `common` and `user` feature modules in `madbyf-auth` with Axon aggregates, ownership/defaults,
verification states, read models/projections, queries, controllers and registration saga/process, using
`scripts/module.sh`.

## File plan
| Action (ADD/MODIFY/DELETE/PROPOSE) | Path | Why |
|---|---|---|
| ADD | `src/main/java/com/madbyf/auth/common/**` | `common` module created with `module.sh new common --type cqs`; shared aggregates, commands/events, views/repositories/projections, query services/controllers. |
| ADD | `src/main/java/com/madbyf/auth/user/**` | `user` module created with `module.sh new user --type cqs --depends-on common`; Account/Profile aggregates, commands/events/views/projections/queries/controllers and saga/process aggregate. |
| ADD | `src/test/java/com/madbyf/auth/common/**` | Aggregate fixture, projection, query and endpoint tests for shared aggregates. |
| ADD | `src/test/java/com/madbyf/auth/user/**` | Aggregate fixture, saga/process fixture, projection, query and endpoint tests for Account/Profile/registration. |
| PROPOSE | `src/main/resources/db/migration/views/V5__user_and_common_views.sql` | Flyway read-model tables for user/common views with audit columns; proposed under `agent/workspace/0120-user-common-modules/proposed/`. |
| ADD | `agent/jobs/implementation/0120-user-common-modules.md` | Implementation summary. |
| ADD | `agent/jobs/tests/0120-user-common-modules.md` | Test report. |
| MODIFY | `agent/jobs/lists/0001-setup.md` | Record 0120 status. |

## Tests
- [ ] Aggregate fixture tests for each aggregate: creation policies, state transitions, rejections, ownership links,
      verification, parent defaults, username/contact/address uniqueness.
- [ ] `UserRegistrationSaga` and `UserRegistrationAggregate` fixture tests: ordered steps, one CompletedStep per
      step, failure terminates process, idempotent/redelivery behavior, compensation request ids.
- [ ] Projection tests: account/profile/common views, replay/reset, duplicate event idempotence, audit fields.
- [ ] Query/controller tests: singular API paths, DTO mapping, problem+json errors, validation, `@Policy` markers.
- [ ] Modulith module verification via `module.sh check` / `AxonModulesTests`.
- [ ] Existing `SecurityConfigTest` remains green; targeted Maven tests run with `-Dprotobuf.skip=true` because no
      proto sources exist in auth yet.

## Out of scope
- Group module/aggregates/controllers.
- PBAC method-security enforcement (job 0119, planned later).
- Actual authentication/credential/OTP flows; common records verification state only.
- Editing protected paths directly; migration is proposed.

## Open questions
None blocking; implementation follows the agreed design decisions.
