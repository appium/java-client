package io.appium.java_client.docs.notes;

import io.appium.java_client.CanAddCommands;
import io.appium.java_client.CommandClashPolicy;
import io.appium.java_client.ExecutesMethod;
import io.appium.java_client.remote.Response;

import java.util.Map;

import static java.util.Objects.requireNonNull;

// --8<-- [start:plugin]
public class NotesPlugin<D extends ExecutesMethod & CanAddCommands> implements HasNotes {
    private final D driver;

    public NotesPlugin(D driver) {
        this.driver = requireNonNull(driver, "Driver");
        driver.addCommands(NotesCommands.COMMANDS, CommandClashPolicy.FAIL);
    }

    // The exact driver type, so the plugin does not hide the methods of the driver
    public D driver() {
        return driver;
    }

    @Override
    public Response execute(String driverCommand, Map<String, ?> parameters) {
        return driver.execute(driverCommand, parameters);
    }

    @Override
    public Response execute(String driverCommand) {
        return driver.execute(driverCommand);
    }
}
// --8<-- [end:plugin]
