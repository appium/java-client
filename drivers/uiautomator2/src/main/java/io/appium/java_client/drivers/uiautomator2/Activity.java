package io.appium.java_client.drivers.uiautomator2;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * This is a simple POJO class to support the {@link StartsActivity}.
 */
@Accessors(chain = true)
@Data
public class Activity {
    private final String appPackage;
    private final String appActivity;
    private String appWaitPackage;
    private String appWaitActivity;
    private String intentAction;
    private String intentCategory;
    private String intentFlags;
    private String optionalIntentArguments;
    private boolean stopApp;

    /**
     * A constructor with two mandatory parameters.
     *
     * @param appPackage  The value for the app package.
     * @param appActivity The value for the app activity.
     */
    public Activity(String appPackage, String appActivity) {
        if (appPackage == null || appPackage.isEmpty()) {
            throw new IllegalArgumentException("App package should be defined as not empty or null string");
        }
        if (appActivity == null || appActivity.isEmpty()) {
            throw new IllegalArgumentException("App activity should be defined as not empty or null string");
        }
        this.appPackage = appPackage;
        this.appActivity = appActivity;
        this.stopApp = true;
    }

}
