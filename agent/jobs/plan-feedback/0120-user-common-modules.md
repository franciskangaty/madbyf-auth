# 0120: plan feedback
Status: approved
## Comments
Owner directed implementation of the agreed `user` and `common` module design:
- Common aggregates independent at `/api/{version}/username`, `/contact`, `/address`, `/geographical-unit`.
- User endpoints singular under `/api/{version}/user/account`, `/profile`, `/registration`.
- Parent aggregates own one default child reference; children reference parent with verification state.
- `UserRegistrationSaga` + `UserRegistrationAggregate` with one completed step per command and `FailStep`
  terminating the process/saga when a failure is found.
- Group module deferred; implementation uses `scripts/module.sh`.
