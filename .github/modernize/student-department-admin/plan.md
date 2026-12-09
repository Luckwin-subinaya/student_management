# Implementation Plan: Department Admin and Student Capacity

## Phases

1. Confirm existing user-department mapping, repositories, and role policy.
2. Pass authenticated identity from the controller and enforce department-scoped access in the service.
3. Enforce the department capacity on create and transfer using a transactional department-row lock.
4. Configure and initialize the superadmin using environment-backed credentials.
5. Add focused service/controller tests and run the backend test suite.

## Task list

- [ ] T001: Scope student reads and writes to the authenticated department admin; enforce capacity on creation and transfer.
- [ ] T002: Pass authenticated identity from `StudentController` to the service.
- [ ] T003: Configure environment-backed superadmin bootstrap credentials and initialize the account securely.
- [ ] T004: Test department ownership, role restrictions, capacity boundaries, and transfer behavior.
- [ ] T005: Implement superadmin-only department-admin create/list/update/delete operations and validated DTOs.
- [ ] T006: Test department-admin management and superadmin authorization.

## Requirement Mapping

| Requirement | Implementation tasks |
|---|---|
| REQ-001 | T003, T004 |
| REQ-002 | T001, T002, T004 |
| REQ-003 | T001, T002, T004 |
| REQ-004 | T001, T004 |
| REQ-005 | T001, T004 |
| REQ-006 | T003, T004 |
| REQ-007 | T001, T003 |
| REQ-008 | T005, T006 |

## Acceptance gate

Complete the focused tests and backend test suite. Verify that department locking and the student count occur in one transaction for additions and transfers.
