package io.appium.java_client.drivers.flutterintegration.commands;

import lombok.Getter;
import lombok.experimental.Accessors;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.internal.Require;

import java.util.Map;

/**
 * The parameters of the Flutter drag and drop gesture.
 */
@Accessors(chain = true)
@Getter
public class DragAndDropParameter extends FlutterCommandParameter {
    private final WebElement source;
    private final WebElement target;

    /**
     * Constructs a new instance of {@code DragAndDropParameter} with the given source and target {@link WebElement}s.
     * Throws an {@link IllegalArgumentException} if either {@code source} or {@code target} is {@code null}.
     *
     * @param source The source {@link WebElement} from which the drag operation starts.
     * @param target The target {@link WebElement} where the drag operation ends.
     * @throws IllegalArgumentException if {@code source} or {@code target} is {@code null}.
     */
    public DragAndDropParameter(WebElement source, WebElement target) {
        Require.precondition(source != null && target != null,
                "Must supply valid source and target element to perform drag and drop event");
        this.source = source;
        this.target = target;
    }

    @Override
    public Map<String, Object> toJson() {
        return Map.of("source", source, "target", target);
    }
}
