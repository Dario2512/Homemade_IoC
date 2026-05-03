Homemade IoC Container
----------------------

This project implements a small homemade IoC container (constructor-based DI) and two example applications demonstrating transitive dependency injection and automatic implementation selection.

Implemented features:
- Constructor-based dependency injection using reflection.
- Configuration via `components.xml` (bean ids, classes, `constructor-arg ref="..."`).
- Transitive injection: dependencies are resolved recursively (e.g., MovieLister -> MovieFinder -> DatabaseAccess -> NetworkCommunicator).
- Multiple implementations selection: support for `primary="true"` in `components.xml` (container picks primary implementation when multiple candidates exist).
- Client API: `ApplicationContext.getBean(Class<T>)` and `getBean(String id)` to retrieve composed objects.
- Cycle detection: `CyclicDependencyException` is thrown when a creation cycle is detected.
- Simple test suite: `tests.TestIoC` validates transitive wiring, primary selection, and cycle detection.

Build & run (zsh):

1. Compile all Java sources:

```bash
mkdir -p out
javac -d out $(find src -name "*.java")
```

2. Run the Movie example:

```bash
java -cp out examples.movie.MainMovieApp
```

3. Run the Notification example:

```bash
java -cp out examples.notify.MainNotifyApp
```

4. Run the test suite (includes cycle detection test):

```bash
java -cp out tests.TestIoC
```

5. Run the setter-injected Movie Lister demo:

```bash
java -cp out examples.movie.MainMovieSetterApp
```

Files of interest:
- `components.xml`: main configuration used by examples.
- `components-cycle.xml`: configuration used by the cycle-detection test.
- `src/ioc/ApplicationContext.java`: the IoC container implementation.
- `src/ioc/BeanDefinition.java`: bean metadata.
- `src/ioc/CyclicDependencyException.java`: thrown on detected cycles.
- `src/examples/movie/*`, `src/examples/notify/*`: example applications.
- `src/tests/TestIoC.java`: simple test harness.  