ALTER TABLE sys_user_role
  ADD CONSTRAINT fk_user_role_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
  ADD CONSTRAINT fk_user_role_role FOREIGN KEY (role_id) REFERENCES sys_role(id) ON DELETE CASCADE;

ALTER TABLE sys_role_permission
  ADD CONSTRAINT fk_role_permission_role FOREIGN KEY (role_id) REFERENCES sys_role(id) ON DELETE CASCADE,
  ADD CONSTRAINT fk_role_permission_permission FOREIGN KEY (permission_id) REFERENCES sys_permission(id) ON DELETE CASCADE;

ALTER TABLE sys_role_dept
  ADD CONSTRAINT fk_role_dept_role FOREIGN KEY (role_id) REFERENCES sys_role(id) ON DELETE CASCADE,
  ADD CONSTRAINT fk_role_dept_dept FOREIGN KEY (dept_id) REFERENCES sys_dept(id) ON DELETE CASCADE;
