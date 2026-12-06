package io.appium.java_client.docs.notes;

import io.appium.java_client.AppiumClientConfig;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.http.HttpClient;
import io.appium.java_client.http.HttpMethod;
import io.appium.java_client.http.HttpRequest;
import io.appium.java_client.remote.AppiumCommandExecutor;
import io.appium.java_client.remote.AppiumW3CHttpResponseCodec;
import org.openqa.selenium.WebDriverException;

import java.net.URL;
import java.util.Map;

// --8<-- [start:client]
public class NotesAdminClient {
    private static final String PREFIX = "/appium/notes";

    private final AppiumW3CHttpResponseCodec responseCodec = new AppiumW3CHttpResponseCodec();
    private final URL baseUrl;
    private final HttpClient httpClient;

    // The same server, HTTP settings and HTTP stack as the driver, no session needed
    public NotesAdminClient(AppiumDriver driver) {
        this(((AppiumCommandExecutor) driver.getCommandExecutor()).getAppiumClientConfig(),
                ((AppiumCommandExecutor) driver.getCommandExecutor()).getHttpClientFactory());
    }

    public NotesAdminClient(AppiumClientConfig clientConfig, HttpClient.Factory httpClientFactory) {
        this.baseUrl = clientConfig.baseUrl();
        this.httpClient = httpClientFactory.createClient(clientConfig);
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> summary() {
        var request = new HttpRequest(HttpMethod.GET, baseUrl.toString().replaceAll("/+$", "") + PREFIX + "/summary");
        var value = responseCodec.decode(httpClient.execute(request)).getValue();
        if (value instanceof WebDriverException) {
            throw (WebDriverException) value;
        }
        return (Map<String, Object>) value;
    }
}
// --8<-- [end:client]
