package smk.systems.svev.mqlib;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import java.time.Duration;
import java.util.concurrent.TimeoutException;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import java.util.logging.Logger;
import smk.systems.svev.mqlib.models.Message;


public class StatusListnerTest {
    private Logger logger = Logger.getLogger(StatusListnerTest.class.getName());

    protected void start() throws IOException, TimeoutException, InterruptedException {
        StatusListner statusListner = new StatusListner("amqp://guest:guest@192.168.2.77:5672", "moalex");

        statusListner.receive((consumerTag, delivery) -> {
            String statusLine = new String(delivery.getBody(), "UTF-8");
            logger.info("statusLine: " + statusLine);

        });
    }
    @Test
    void someLibraryMethodReturnsTrue() throws IOException, InterruptedException, TimeoutException {

         assertTimeoutPreemptively(Duration.ofMillis(5000), new Executable() {
             @Override
             public void execute() throws Throwable {
                 start();
                 logger.info("someLibraryMethodReturnsTrue()");
             }
         });

//        assertTrue(true, "someLibraryMethod should return 'true'");
    }
}
