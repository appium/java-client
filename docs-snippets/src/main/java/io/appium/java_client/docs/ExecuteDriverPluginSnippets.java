package io.appium.java_client.docs;

import io.appium.java_client.drivers.chromium.ChromiumDriver;
import io.appium.java_client.drivers.chromium.options.ChromiumOptions;
import io.appium.java_client.plugins.executedriver.ExecuteDriverPlugin;
import io.appium.java_client.plugins.executedriver.ScriptOptions;
import io.appium.java_client.plugins.executedriver.ScriptType;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;

import java.net.MalformedURLException;
import java.net.URI;

@SuppressWarnings("unused")
class ExecuteDriverPluginSnippets {
    void run() throws MalformedURLException {
        // --8<-- [start:run]
        var options = new ChromiumOptions()
                .setPlatformName("mac")
                .withBrowserName("chrome");
        var driver = new ChromiumDriver(URI.create("http://127.0.0.1:4723").toURL(), options);
        try {
            var scripts = new ExecuteDriverPlugin<>(driver);
            driver.get("https://appium.io");

            var value = scripts.executeDriverScript(
                    "const heading = await driver.$('h1'); return await heading.getText();");
            System.out.println(value.getResult());
        } finally {
            driver.quit();
        }
        // --8<-- [end:run]
    }

    void logsAndOptions(ExecuteDriverPlugin<ChromiumDriver> scripts) {
        // --8<-- [start:options]
        var value = scripts.executeDriverScript(
                "console.log('checking'); console.warn('slow page'); return await driver.getTitle();",
                new ScriptOptions()
                        .withScriptType(ScriptType.WEBDRIVERIO)
                        .withTimeout(30_000));

        var title = (String) value.getResult();
        var info = value.getLogs().get("log");  // what the script printed with console.log
        var warnings = value.getLogs().get("warn");
        // --8<-- [end:options]
    }

    void localServer() {
        // --8<-- [start:server]
        AppiumDriverLocalService service = new AppiumServiceBuilder()
                .withArgument(GeneralServerFlag.USE_PLUGINS, "execute-driver")
                .withArgument(GeneralServerFlag.ALLOW_INSECURE, "chromium:execute_driver_script")
                .build();
        service.start();
        // --8<-- [end:server]
    }
}
