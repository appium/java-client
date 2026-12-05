package io.appium.java_client.drivers.xcuitest;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class XCUITestSyslogListenerTest extends AppXCUITestTest {

    @Test
    public void verifySyslogListenerCanBeAssigned() {
        final Semaphore messageSemaphore = new Semaphore(1);
        final Duration timeout = Duration.ofSeconds(15);

        driver.addSyslogMessagesListener(msg -> messageSemaphore.release());
        driver.addSyslogConnectionListener(() -> System.out.println("Connected to the web socket"));
        driver.addSyslogDisconnectionListener(() -> System.out.println("Disconnected from the web socket"));
        driver.addSyslogErrorsListener(Throwable::printStackTrace);
        try {
            driver.startSyslogBroadcast();
            messageSemaphore.acquire();
            // This is needed for pushing some internal log messages
            driver.runAppInBackground(Duration.ofSeconds(1));
            assertTrue(messageSemaphore.tryAcquire(timeout.toMillis(), TimeUnit.MILLISECONDS),
                    String.format("Didn't receive any log message after %d:%02d:%02d timeout",
                    timeout.toHours(), timeout.toMinutesPart(), timeout.toSecondsPart()));
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        } finally {
            messageSemaphore.release();
            driver.stopSyslogBroadcast();
        }
    }
}
