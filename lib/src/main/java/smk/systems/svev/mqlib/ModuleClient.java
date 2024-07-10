package smk.systems.svev.mqlib;

import com.rabbitmq.client.*;
import smk.systems.svev.mqlib.common.Condition;
import smk.systems.svev.mqlib.models.Message;
import smk.systems.svev.mqlib.models.ModuleName;
import smk.systems.svev.mqlib.models.Status;
import java.io.IOException;
import java.util.concurrent.TimeoutException;

public class ModuleClient extends Client {
    /**
     * New ModuleClient by ModuleName
     * @param moduleName
     * @param prefix
     * @param url
     * @throws IOException
     * @throws TimeoutException
     * @see Client
     * @see ConsumerFactory
     * @see ModuleName
     * @see smk.systems.svev.mqlib.common.RabbitConnection
     */
    public ModuleClient(ModuleName moduleName, String prefix, String url) throws IOException, TimeoutException {
        super(moduleName, prefix, url);
    }
}
