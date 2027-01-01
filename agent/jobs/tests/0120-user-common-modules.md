# 0120: tests

| Acceptance check | Test | Result (pass/fail/not run) |
|---|---|---|
| Username reserve/assign/release/expire/ownership | `common.command.domain.aggregate.UsernameAggregateTests` | pass |
| Contact reserve/verify/multi-owner/rejection | `common.command.domain.aggregate.ContactAggregateTests` | pass |
| Address add/verify/remove | `common.command.domain.aggregate.AddressAggregateTests` | pass |
| Geographical unit create/verify/reject/retire/self-parent | `common.command.domain.aggregate.GeographicalUnitAggregateTests` | pass |
| Address requires verified geographical unit | `common.command.api.service.AddressCommandServiceTest` | pass |
| Common projections mapping/verification | `common.query.projection.CommonProjectionTests` | pass |
| Common query DTO mapping | `common.query.service.CommonQueryServiceTests` | pass |
| Account defaults/lifecycle/security state | `user.command.domain.aggregate.AccountAggregateTests` | pass |
| Profile business state/lifecycle | `user.command.domain.aggregate.ProfileAggregateTests` | pass |
| Registration process one step per command and fail termination | `user.saga.domain.aggregate.UserRegistrationAggregateTests` | pass |
| Registration saga start dispatch | `user.saga.domain.saga.UserRegistrationSagaTests` | pass |
| User projections/audit view mapping | `user.query.projection.UserProjectionTests` | pass |
| Singular endpoint paths and @Policy annotations | `user.command.api.controller.EndpointContractTests` | pass |
| Modulith module verification | `AxonModulesTests` | pass |
| Existing security slice tests | `config.SecurityConfigTest` | pass |
| Existing audit/Axon tests | existing targeted suite | pass |
| Full boot context with Postgres/Vault | `AuthApplicationTests` | not run/failed due no Postgres/Vault (environment) |

Tests executed with `./mvnw -Dprotobuf.skip=true -Dtest='!AuthApplicationTests' test` and targeted runs; no tests deleted or disabled.
