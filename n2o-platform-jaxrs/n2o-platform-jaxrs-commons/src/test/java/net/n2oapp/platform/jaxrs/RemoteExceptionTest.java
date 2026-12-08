package net.n2oapp.platform.jaxrs;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class RemoteExceptionTest {

    @Test
    void restoresStackTraceFrames() {
        RemoteException exception = new RemoteException(new String[]{
                "java.lang.IllegalStateException: Remote failure",
                "\tat net.example.Service.run(Service.java:42)",
                "\tat java.base/java.lang.Thread.run(Thread.java:2147483647)",
                "\tat net.example.Service.call(Native Method)"
        });

        assertEquals("java.lang.IllegalStateException: Remote failure", exception.getMessage());
        assertArrayEquals(new StackTraceElement[]{
                new StackTraceElement("net.example.Service", "run", "Service.java", 42),
                new StackTraceElement("java.base/java.lang.Thread", "run", "Thread.java", Integer.MAX_VALUE)
        }, exception.getStackTrace());
    }

    @Test
    void skipsMalformedFramesAndKeepsValidOnes() {
        RemoteException exception = new RemoteException(new String[]{
                "Remote failure",
                "\tat net.example.Service.run(Service.java:2147483648)",
                "\tat run(Service.java:42)",
                "\tat net.example.Service.run(Service.java:)",
                "\tat net.example.Service.run(Service.java:+1)",
                "\tat net.example.Service.run(Service\n.java:42)",
                null,
                "\tat net.example.Service.run(Service.java:00042)"
        });

        assertArrayEquals(new StackTraceElement[]{
                new StackTraceElement("net.example.Service", "run", "Service.java", 42)
        }, exception.getStackTrace());
    }
}
