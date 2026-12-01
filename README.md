# ecr-helper

Minimal library that reproduces this Kotlin DSL error on a TeamCity server:

```
java.lang.NoClassDefFoundError: software/amazon/awssdk/services/ecr/EcrClient
  at com.example.teamcity.ecr.ECR.<clinit>(ECR.kt)
```

`ECR.kt` uses the AWS ECR SDK, but `pom.xml` declares `software.amazon.awssdk:ecr` with
`<scope>provided</scope>`. The published POM therefore does not make the SDK a transitive
dependency, so TeamCity does not put it on the DSL classpath. Settings that call
`namesAndTags()` compile, then fail at runtime.

## Use from `.teamcity/pom.xml`

```xml
<repository>
  <id>ecr-helper-repo</id>
  <url>https://raw.githubusercontent.com/DariaKrup/ecr-helper/main/maven-repo</url>
</repository>

<dependency>
  <groupId>com.example.teamcity</groupId>
  <artifactId>ecr-helper</artifactId>
  <version>1.0</version>
</dependency>
```

Fix / workaround: also declare `software.amazon.awssdk:ecr` (2.59.14) directly in `.teamcity/pom.xml`,
or publish the library with the SDK as a `compile`/`runtime` dependency.

## Rebuild `maven-repo/`

```bash
mvn deploy -DaltDeploymentRepository=local::file://$PWD/maven-repo
```

Built with Kotlin 2.0.21 (same as the TeamCity DSL compiler) and JDK 21.
