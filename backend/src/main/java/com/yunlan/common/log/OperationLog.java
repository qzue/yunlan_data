package com.yunlan.common.log;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface OperationLog {

    /** 模块名称 */
    String module();

    /** 操作类型：VIEW/EXPORT/IMPORT/CREATE/UPDATE/DELETE/DOWNLOAD/EXECUTE/LOGIN/LOGOUT */
    String type();

    /** 操作名称 */
    String name();

    /** 默认不记录方法参数，避免 DTO、Token 或文件内容误入审计库。 */
    boolean includeParameters() default false;
}
