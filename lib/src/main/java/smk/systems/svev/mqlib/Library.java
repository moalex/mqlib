package smk.systems.svev.mqlib;
import smk.systems.svev.mqlib.config.Connection;
import java.util.logging.Logger;

public class Library {
    Logger logger = Logger.getLogger(Library.class.getName());
    public boolean someLibraryMethod() {

        Connection connection = new Connection();
//        logger.info("getExchangeName(): " + connection.getExchangeName());
        return true;
    }
}
