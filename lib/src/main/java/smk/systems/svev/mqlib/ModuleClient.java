package smk.systems.svev.mqlib;

import com.rabbitmq.client.*;
import smk.systems.svev.mqlib.common.Condition;
import smk.systems.svev.mqlib.models.Message;
import smk.systems.svev.mqlib.models.ModuleName;
import smk.systems.svev.mqlib.models.Status;
import java.io.IOException;
import java.util.concurrent.TimeoutException;

public class ModuleClient extends Client {

    public ModuleClient(ModuleName moduleName, String prefix, String url) throws IOException, TimeoutException {
        super(moduleName, prefix, url);
    }

}
