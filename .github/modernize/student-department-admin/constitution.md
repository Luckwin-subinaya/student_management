# Student Department Admin Feature Principles

- Do not add entity tables; use the existing `app_users`, `departments`, and `students` tables.
- Enforce roles, department ownership, and student limits on the backend.
- Never accept a user's role or department assignment as authoritative registration input.
- Keep bootstrap credentials outside source code and encode passwords before persistence.
- Perform department capacity checks and writes in one transaction while holding a lock on the target department.
- Preserve regular users' existing student read access unless a requirement explicitly changes it.
