package tests;

import ioc.ApplicationContext;
import ioc.CyclicDependencyException;

import examples.movie.MovieFinder;
import examples.movie.MovieLister;

public class TestIoC {
    public static void main(String[] args) throws Exception {
        int failures = 0;

        // Test 1: transitive injection
        try {
            ApplicationContext ctx = new ApplicationContext("components.xml");
            MovieLister l = ctx.getBean(MovieLister.class);
            if (l == null) throw new AssertionError("MovieLister is null");
            System.out.println("Test1 passed: MovieLister created");
        } catch (Throwable t) {
            failures++;
            System.out.println("Test1 FAILED: " + t);
        }

        // Test 2: primary selection
        try {
            ApplicationContext ctx = new ApplicationContext("components.xml");
            MovieFinder f = ctx.getBean(MovieFinder.class);
            String cls = f.getClass().getName();
            if (!cls.endsWith("MovieFinderImplA")) throw new AssertionError("Expected MovieFinderImplA, got " + cls);
            System.out.println("Test2 passed: primary MovieFinder selected: " + cls);
        } catch (Throwable t) {
            failures++;
            System.out.println("Test2 FAILED: " + t);
        }

        // Test 2.5: setter injection
        try {
            ApplicationContext ctx = new ApplicationContext("components.xml");
            Object ml = ctx.getBean("movieListerSetter");
            if (ml == null) throw new AssertionError("movieListerSetter is null");
            System.out.println("Test2.5 passed: setter-injected MovieLister created: " + ml.getClass().getName());
        } catch (Throwable t) {
            failures++;
            System.out.println("Test2.5 FAILED: " + t);
        }

        // Test 3: cycle detection
        try {
            ApplicationContext ctx = new ApplicationContext("components-cycle.xml");
            Object a = ctx.getBean("a");
            failures++;
            System.out.println("Test3 FAILED: cycle not detected, created: " + a);
        } catch (CyclicDependencyException cde) {
            System.out.println("Test3 passed: cycle detected: " + cde.getMessage());
        } catch (Throwable t) {
            failures++;
            System.out.println("Test3 FAILED (unexpected): " + t);
        }

        if (failures > 0) {
            System.out.println(failures + " test(s) FAILED");
            System.exit(1);
        } else {
            System.out.println("All tests passed");
            System.exit(0);
        }
    }
}
