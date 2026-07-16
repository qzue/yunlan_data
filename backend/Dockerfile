# 云揽后端：多阶段构建（Maven 编译 -> JRE 运行）
FROM maven:3.9-eclipse-temurin-17@sha256:1ed5d1f54416b706707b4f3238f63a20bb06aab27c6d240090a2bb9ad895ed45 AS dependencies
WORKDIR /app
COPY pom.xml .
# 依赖层缓存
RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests dependency:go-offline

FROM dependencies AS test
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -q test

FROM dependencies AS build
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -q package -DskipTests

FROM eclipse-temurin:17-jre@sha256:1824944ef1bd572d1ff0952afeb2fec7931d77c972c4fbc4dfcdf89f758fb490
WORKDIR /app
COPY --from=build /app/target/yunlan-backend-*.jar app.jar
RUN groupadd --system yunlan && useradd --system --gid yunlan --home-dir /app yunlan \
    && chown -R yunlan:yunlan /app
USER yunlan
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
