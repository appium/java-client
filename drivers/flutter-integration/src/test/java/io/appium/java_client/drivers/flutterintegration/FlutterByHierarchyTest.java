package io.appium.java_client.drivers.flutterintegration;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FlutterByHierarchyTest {

    private final Gson gson = new Gson();

    @Test
    void flutterDescendantLocatorIsValidJsonWithExpectedShape() {
        FlutterBy of = FlutterBy.flutterType("myType");
        FlutterBy matching = FlutterBy.flutterText("myText");

        String locatorString = (String) FlutterBy.flutterDescendant(of, matching, true, false)
                .getRemoteParameters().value();

        @SuppressWarnings("unchecked")
        Map<String, Object> locator = gson.fromJson(locatorString, Map.class);
        assertEquals(Map.of("using", "-flutter type", "value", "myType"), locator.get("of"));
        assertEquals(Map.of("using", "-flutter text", "value", "myText"), locator.get("matching"));
        assertEquals(Map.of("matchRoot", true, "skipOffstage", false), locator.get("parameters"));
    }

    @Test
    void flutterAncestorLocatorIsValidJsonWithExpectedShape() {
        FlutterBy of = FlutterBy.flutterKey("myKey");
        FlutterBy matching = FlutterBy.flutterSemanticsLabel("myLabel");

        String locatorString = (String) FlutterBy.flutterAncestor(of, matching, true).getRemoteParameters().value();

        @SuppressWarnings("unchecked")
        Map<String, Object> locator = gson.fromJson(locatorString, Map.class);
        assertEquals(Map.of("using", "-flutter key", "value", "myKey"), locator.get("of"));
        assertEquals(Map.of("using", "-flutter semantics label", "value", "myLabel"), locator.get("matching"));
        assertEquals(Map.of("matchRoot", true), locator.get("parameters"));
    }
}
