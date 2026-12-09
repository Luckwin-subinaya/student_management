# Architecture: Department Admin and Student Capacity

## Existing components

- `AppUser` persists authentication identity, role, and its optional department association.
- `Department` and `Student` already represent departments and student ownership.
- `StudentController` receives the authenticated principal and passes its username to `StudentService`.
- `StudentService` loads the persisted user and applies role and department checks before accessing students.
- `StudentRepository` provides department-scoped retrieval and counts.
- `DepartmentRepository.findByIdForUpdate` locks the target department row.
- `SecurityConfig` limits student endpoint roles and reserves `/admin/department-admins/**` for the superadmin.
- `SuperAdminInitializer` creates the configured initial superadmin with a password hash and prevents a second superadmin.

## Write flow

1. Authenticate the request and authorize its role in the security filter chain.
2. Pass the authenticated username from the controller to the service; do not trust a submitted department ID as proof of ownership.
3. Resolve the persisted user and confirm `DEPARTMENT_ADMIN` role and assigned department.
4. For creation, require the submitted department to match the admin's assigned department. For update, first confirm the existing student belongs to that admin.
5. If the destination differs from the current department, load and lock the destination department, count its students, and reject when the count is already 50.
6. Save within the same transaction so concurrent creations and transfers to that department serialize on its row lock.

## Read flow

- Regular users retain existing broad student read access.
- Department admins receive department-scoped lists and searches; individual student reads outside their department return not found.
- Superadmins have no student endpoint access.

## Department-admin management API

- `DepartmentAdminController` exposes create/list/update/delete operations at `/admin/department-admins`.
- Every operation passes the authenticated username to `DepartmentAdminService`, which verifies the persisted actor has the `SUPERADMIN` role.
- `DepartmentAdminResponse` exposes only the account ID, username, and department details.
- Deletion removes refresh tokens before deleting the account.

## Errors

- Missing student/department: existing not-found responses.
- Student limit reached: HTTP 409 Conflict.
- Role or department ownership violation: HTTP 403 Forbidden; use not-found for out-of-scope individual student IDs to avoid disclosing their existence.
