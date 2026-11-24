# The image Railway builds and runs. The README's "Deploy it" section has the steps.
#
# Two stages. The first has the JDK and Maven and builds the jar. The second has only a JRE and
# the jar's layers, and runs as a user that isn't root.

FROM eclipse-temurin:27-jdk AS build
WORKDIR /build

# The dependencies get a layer of their own, so a code change doesn't download them all again.
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN ./mvnw --batch-mode --quiet dependency:go-offline

# The tests aren't compiled here. They need Docker for Postgres, which a build hasn't got.
# The jte plugin precompiles the templates into the jar during package.
COPY src/main src/main
RUN ./mvnw --batch-mode --quiet -Dmaven.test.skip=true package \
	&& cp target/vegacon-*.jar application.jar \
	&& java -Djarmode=tools -jar application.jar extract --layers --destination extracted


FROM eclipse-temurin:27-jre

# A fixed id, so it's the same user on every build
RUN groupadd --system --gid 10001 vegacon \
	&& useradd --system --uid 10001 --gid vegacon --no-create-home --shell /usr/sbin/nologin vegacon

WORKDIR /app
# Least likely to change first, so a normal deploy only replaces the last, small layer
COPY --from=build /build/extracted/dependencies/ ./
COPY --from=build /build/extracted/spring-boot-loader/ ./
COPY --from=build /build/extracted/snapshot-dependencies/ ./
COPY --from=build /build/extracted/application/ ./

USER vegacon

# The image is only ever the public site. Railway's variables can still override it.
ENV SPRING_PROFILES_ACTIVE=prod

# A fixed heap instead of a share of the machine. If it runs out, the JVM stops and Railway
# starts a fresh one. Override JAVA_OPTS on Railway to change it.
ENV JAVA_OPTS="-Xmx512m -XX:+ExitOnOutOfMemoryError"

# Railway sets PORT and the prod profile listens on it. 8080 when nothing is set.
EXPOSE 8080

# exec, so the JVM is process 1 and gets Railway's SIGTERM
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar application.jar"]
