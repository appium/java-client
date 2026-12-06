# Images Plugin

The [images plugin](https://github.com/appium/appium/tree/master/packages/images-plugin) does image work on the Appium
server with OpenCV. It does two things: it compares two images (similarity, an image inside another image, matching
features), and it finds an element on the screen by a template image. `ImagesPlugin` and `ImagesBy` are the Java side.

Install the plugin on the server and start the server with it:

```bash
appium plugin install images
appium --use-plugins=images
```

## At a Glance

| | |
|---|---|
| Artifact | `io.appium:images-plugin` |
| Package | `io.appium.java_client.plugins.images` (the comparison classes are in `...images.comparison`) |
| Main class | [`ImagesPlugin`](../api/io/appium/java_client/plugins/images/ImagesPlugin.html) |
| Other classes | [`ImagesBy`](../api/io/appium/java_client/plugins/images/ImagesBy.html), [`ImagesOptions`](../api/io/appium/java_client/plugins/images/ImagesOptions.html), [`ImagesSetting`](../api/io/appium/java_client/plugins/images/ImagesSetting.html), [`ScreenshotState`](../api/io/appium/java_client/plugins/images/ScreenshotState.html) |
| Server plugin name | `images` |

## Installation

Add the BOM once and name the module without a version.

=== "Gradle"

    ```gradle
    dependencies {
        implementation platform('io.appium:bom:{{ bom_version }}')
        implementation 'io.appium:images-plugin'
    }
    ```

=== "Maven"

    ```xml
    <dependencyManagement>
      <dependencies>
        <dependency>
          <groupId>io.appium</groupId>
          <artifactId>bom</artifactId>
          <version>{{ bom_version }}</version>
          <type>pom</type>
          <scope>import</scope>
        </dependency>
      </dependencies>
    </dependencyManagement>

    <dependencies>
      <dependency>
        <groupId>io.appium</groupId>
        <artifactId>images-plugin</artifactId>
      </dependency>
    </dependencies>
    ```

The module brings the core `io.appium:java-client` with it.

## Wrap the Driver

`ImagesPlugin` wraps the driver of a session. It registers the comparison command in the driver and keeps the driver
class: `images.driver()` returns the driver as the exact type you gave. The driver must implement `HasSettings` and
`CanAddCommands`, as every `AppiumDriver` does.

```java
--8<-- "ImagesPluginSnippets.java:wrap"
```

The second form sets the image settings of the session when the plugin is created, see [Settings](#settings).

## Find an Element by Image

`ImagesBy.image(...)` is a locator with the `-image` strategy. The template is a base64 string or a `File`, which the
method reads and encodes.

```java
--8<-- "ImagesPluginSnippets.java:find"
```

The result is a normal `WebElement`, but it only holds a screen region. The server docs list what you can call on it:
`click`, `isDisplayed`, `getSize`, `getLocation`, `getRect`, `getAttribute`. Other commands, such as `sendKeys`, are not
supported. A click is a tap in the middle of the region.

```java
--8<-- "ImagesPluginSnippets.java:element"
```

## Compare Images

`ImagesPlugin` implements [`ComparesImages`](../api/io/appium/java_client/plugins/images/ComparesImages.html). Each of
the three methods has two forms: `File` arguments, which the client reads and encodes, and `byte[]` arguments, which
must already be base64 encoded. Each takes an optional options object.

| Method | Server mode | Use it to |
|---|---|---|
| `getImagesSimilarity` | `getSimilarity` | Get a score of how much two images of the same size are alike. |
| `findImageOccurrence` | `matchTemplate` | Find a smaller image inside a bigger one. |
| `matchImagesFeatures` | `matchFeatures` | Match two images that may be rotated or scaled against each other. |

All three options classes have `withEnabledVisualization()`. With it, the result has `getVisualization()` (a base64
PNG as `byte[]`) and `storeVisualization(File)`. Without it, these methods throw an `IllegalStateException`.

### Similarity

```java
--8<-- "ImagesPluginSnippets.java:similarity"
```

### Occurrence of an Image

`withThreshold` sets the minimum match and `enableMultiple` returns all matches. `withMatchNeighbourThreshold` is the
pixel distance between matches that count as one (10 by default, only with multiple matches). With `enableMultiple`,
use `getMultiple()` and the `getRect(index)` and `getScore(index)` variants; `hasMultiple()` tells which shape the
result has.

```java
--8<-- "ImagesPluginSnippets.java:occurrence"
```

### Matched Features

The options pick the OpenCV detector (`FeatureDetector`), the matching function (`MatchingFunction`) and the good
matches factor, which must be greater than 1. The result has the count of matched points, the total count and the
points and rectangles in both images.

```java
--8<-- "ImagesPluginSnippets.java:features"
```

## Settings

The plugin has settings that tune the image search. Set them one by one with `ImagesPlugin.setSetting`, or several at
once with `ImagesOptions`, in the constructor or in `setSettings`. The defaults below are the ones of the server docs.

```java
--8<-- "ImagesPluginSnippets.java:settings"
```

| `ImagesOptions` method | Setting (`ImagesSetting`) | Server default |
|---|---|---|
| `matchThreshold(double)`, from 0 to 1 | `imageMatchThreshold` (`IMAGE_MATCH_THRESHOLD`) | 0.4 |
| `matchMethod(String)` | `imageMatchMethod` (`IMAGE_MATCH_METHOD`) | not set |
| `fixScreenshotDims(boolean)` | `fixImageFindScreenshotDims` (`FIX_IMAGE_FIND_SCREENSHOT_DIMENSIONS`) | `true` |
| `fixTemplateSize(boolean)` | `fixImageTemplateSize` (`FIX_IMAGE_TEMPLATE_SIZE`) | `false` |
| `fixTemplateScale(boolean)` | `fixImageTemplateScale` (`FIX_IMAGE_TEMPLATE_SCALE`) | `false` |
| `defaultTemplateScale(double)`, above 0 | `defaultImageTemplateScale` (`DEFAULT_IMAGE_TEMPLATE_SCALE`) | 1.0 |
| `checkElementStaleness(boolean)` | `checkForImageElementStaleness` (`CHECK_IMAGE_ELEMENT_STALENESS`) | `true` |
| `autoUpdateElementPosition(boolean)` | `autoUpdateImageElementPosition` (`UPDATE_IMAGE_ELEMENT_POSITION`) | `false` |
| `elementTapStrategy(TapStrategy)` | `imageElementTapStrategy` (`IMAGE_ELEMENT_TAP_STRATEGY`) | `W3C_ACTIONS` |
| `matchedImageResult(boolean)` | `getMatchedImageResult` (`GET_MATCHED_IMAGE_RESULT`) | `false` |

The builder rejects a threshold outside 0 to 1, a scale that is not a finite positive number and an empty match method.
What each setting does is described in the
[server docs](https://github.com/appium/appium/blob/master/packages/images-plugin/docs/find-by-image.md#related-settings).
`TapStrategy` has `W3C_ACTIONS` and `TOUCH_ACTIONS`; use the second only if the driver cannot do W3C actions.

## Wait for the Screen to Change

`ScreenshotState` compares the screen now with a remembered screenshot, using the similarity score of the plugin. It
needs a `ComparesImages` and a supplier of the current screenshot.

```java
--8<-- "ImagesPluginSnippets.java:state"
```

`verifyChanged(timeout, minScore)` returns when the score drops below `minScore`, `verifyNotChanged` when it is at least
`minScore`. On a timeout they throw `ScreenshotState.ScreenshotComparisonTimeout`, which has the last score
(`getCurrentScore()`). The interval between the comparisons is 500 ms, `setComparisonInterval` changes it.

## What the Server Needs

- The plugin installed and enabled (`--use-plugins=images`).
- OpenCV on the server side: the plugin depends on the `@appium/opencv` package. The Javadoc of `ImagesBy` says the
  `-image` strategy needs it.
- A driver that can take screenshots for the element search, because the plugin matches the template against a
  screenshot of the screen.
- No flag. The plugin adds the `compare_images` route and the `-image` strategy; it does not need an insecure feature.

## Limitations

- This module has no end-to-end test yet. Its unit tests check, with a fake driver, the route, the command parameters,
  the settings and the locator. The behaviour of the server side described above is taken from the plugin docs.
- Image elements support the few commands listed above; the rest of the element API does not work on them.
- The `byte[]` methods expect base64 data, not raw image bytes.

Coming from v11? `AppiumDriver` no longer has the image methods, `Setting.IMAGE_*` became `ImagesSetting`, and the image
locator moved to `ImagesBy`. See the [migration guide](../v11-to-v12-migration-guide.md#the-plugins).

## See Also

- [Image comparison](https://github.com/appium/appium/blob/master/packages/images-plugin/docs/image-comparison.md) and
  [find by image](https://github.com/appium/appium/blob/master/packages/images-plugin/docs/find-by-image.md) in the
  plugin docs
- [Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md)
- [Storage plugin](storage.md), [Execute driver plugin](execute-driver.md)
