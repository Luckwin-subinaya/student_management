# Department Admin and Student Capacity Feature

## Requirements

### REQ-001: Role-safe public registration
Public registration creates regular `USER` accounts only. It must not accept a role or department assignment from the client. Admin roles are assigned only through trusted server-side provisioning or superadmin operations.

### REQ-002: Department-scoped administration
A department admin is associated with one existing department. Department admins can read and manage students that belong to their assigned department. A department admin cannot create students directly in another department.

### REQ-003: Student transfers
A department admin may update a student they currently own and select another existing department as the destination. After the transfer, the student is outside that admin's department scope. The destination department must have fewer than 50 students before the transfer.

### REQ-004: Department student capacity
No department may exceed 50 students through student creation or transfer. The backend must enforce the limit under concurrent requests, not rely on frontend validation.

### REQ-005: Superadmin boundary
Only a `SUPERADMIN` may access department-admin management endpoints. The superadmin does not get student read or write access in this feature.

### REQ-006: Environment-based superadmin bootstrap
Superadmin bootstrap username and password are read from environment-backed application properties. The password is BCrypt-encoded before it is stored. No plaintext credential is committed to source.

### REQ-007: Existing data model constraint
Reuse existing tables and entities. Do not create a new entity table.

### REQ-008: Superadmin department-admin management
The superadmin can create, list, update/reassign, and remove department-admin accounts. Each department admin is associated with one existing department. Management responses must not expose password hashes.

## Acceptance criteria

- Public registration cannot create `DEPARTMENT_ADMIN` or `SUPERADMIN` accounts.
- A department admin's student list and searches return only students in the admin's assigned department.
- A department admin cannot read, update, or delete a student outside their department.
- A department admin can add students only to their assigned department.
- A transfer is allowed only for a student currently in the admin's department and only when the target department has capacity.
- The 51st student creation or transfer into a department is rejected with a conflict response; parallel writes cannot overfill the department.
- Regular users retain existing read access. Superadmins are excluded from student endpoints and can access only admin-management routes.
- Superadmin bootstrap configuration uses environment variables and persists only a password hash.
- Only the superadmin can create, list, update/reassign, or remove department-admin accounts.
- Department-admin creation validates username, password, and existing department; updates can reassign a department and optionally change the password.
- Removing a department admin also removes their refresh tokens so the existing foreign key does not prevent deletion.
- No new entity table is introduced.
