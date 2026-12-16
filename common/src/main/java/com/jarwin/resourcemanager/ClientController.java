package com.jarwin.resourcemanager;

import net.minecraft.client.resources.language.I18n;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.jarwin.resourcemanager.core.ScanController;

public class ClientController {
    private static final Logger LOGGER = LoggerFactory.getLogger(ClientController.class);

    public static void onSetup() {
        LOGGER.debug(I18n.get("resourcemanager.debug.init"));
        ResourceManager.config().load();

        ScanController.INSTANCE.init();
    }
}
