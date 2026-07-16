-- 已有环境可能保留旧版角色授权；内置无敏感权限角色必须与当前权限基线一致。
DELETE rp
FROM sys_role_permission rp
JOIN sys_role r ON r.id = rp.role_id AND r.deleted = 0
JOIN sys_permission p ON p.id = rp.permission_id AND p.deleted = 0
WHERE r.role_code IN ('SALES', 'OPERATION', 'DATA_ANALYST', 'AUDITOR')
  AND p.permission_code = 'data:sensitive:phone:view';
