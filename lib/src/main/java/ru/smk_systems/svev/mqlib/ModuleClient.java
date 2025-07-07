package ru.smk_systems.svev.mqlib;

import ru.smk_systems.svev.mqlib.models.ModuleName;

import java.io.IOException;
import java.util.concurrent.TimeoutException;

public class ModuleClient extends Client {
    /**
     * New ModuleClient by ModuleName with automaticRecoveryEnabled is true
     * @param moduleName
     * @param prefix
     * @param url
     * @throws IOException
     * @throws TimeoutException
     * @see Client
     * @see ClientConsumerFactory
     * @see ModuleName
     * @see ru.smk_systems.svev.mqlib.common.RabbitConnection
     */
    public ModuleClient(ModuleName moduleName, String prefix, String url) throws IOException, TimeoutException {
        super(moduleName, prefix, url);
    }

    /**
     * New ModuleClient by ModuleName
     * @param moduleName
     * @param prefix
     * @param url
     * @param automaticRecoveryEnabled
     * @throws IOException
     * @throws TimeoutException
     * @see Client
     * @see ClientConsumerFactory
     * @see ModuleName
     * @see ru.smk_systems.svev.mqlib.common.RabbitConnection
     */
    public ModuleClient(ModuleName moduleName, String prefix, String url, Boolean automaticRecoveryEnabled) throws IOException, TimeoutException {
        super(moduleName, prefix, url, automaticRecoveryEnabled, null);
    }

    /**
     *
     * @param moduleName
     * @param prefix
     * @param url
     * @param maxInboundMessageBodySize
     * @throws IOException
     * @throws TimeoutException
     */
    public ModuleClient(ModuleName moduleName, String prefix, String url, Integer maxInboundMessageBodySize) throws IOException, TimeoutException {
        super(moduleName, prefix, url, true, maxInboundMessageBodySize);
    }
}
