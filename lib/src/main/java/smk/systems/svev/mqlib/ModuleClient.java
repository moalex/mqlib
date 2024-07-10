package smk.systems.svev.mqlib;

import smk.systems.svev.mqlib.models.ModuleName;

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
     * @see ClientConsumerFactory
     * @see ModuleName
     * @see smk.systems.svev.mqlib.common.RabbitConnection
     */
    public ModuleClient(ModuleName moduleName, String prefix, String url) throws IOException, TimeoutException {
        super(moduleName, prefix, url);
    }
}
