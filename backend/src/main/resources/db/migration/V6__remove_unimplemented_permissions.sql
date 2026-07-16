-- Remove permissions that have no matching API or UI implementation.
-- Existing role relationships must be removed first because V4 adds foreign keys.
DELETE rp
FROM sys_role_permission rp
JOIN sys_permission p ON p.id = rp.permission_id
WHERE p.permission_code IN (
    'data:import:retry',
    'system:datascope:edit',
    'system:dict:edit',
    'system:cache:clean'
);

DELETE FROM sys_permission
WHERE permission_code IN (
    'data:import:retry',
    'system:datascope:edit',
    'system:dict:edit',
    'system:cache:clean'
);
