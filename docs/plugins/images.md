# Images Plugin

The [images plugin](https://github.com/appium/appium/tree/master/packages/images-plugin) does image work on the Appium
server with OpenCV. It does two things: it compares two images (similarity, an image inside another image, matching
features), and it finds an element on the screen by a template image. The Java side is in the core artifact: the
`ComparesImages` interface that every `AppiumDriver` implements, the `AppiumBy.image` locator, the image `Setting`
constants and `ScreenshotState`.

Install the plugin on the server and start the server with it:

```bash
appium plugin install images
appium --use-plugins=images
```

## At a Glance

| | |
|---|---|
| Artifact | `io.appium:java-client` (nothing else to add) |
| Interface | [`ComparesImages`](../api/io/appium/java_client/ComparesImages.html), implemented by [`AppiumDriver`](../api/io/appium/java_client/AppiumDriver.html) |
| Locator | [`AppiumBy.image(String)`](../api/io/appium/java_client/AppiumBy.html) (the `-image` strategy) |
| Settings | [`Setting`](../api/io/appium/java_client/Setting.html) constants named `IMAGE_*`, `*_IMAGE_*` and `GET_MATCHED_IMAGE_RESULT` |
| Helper | [`ScreenshotState`](../api/io/appium/java_client/ScreenshotState.html) |
| Options and results | Package `io.appium.java_client.imagecomparison` |
| Server plugin name | `images` |

## Installation

The plugin client is part of the core artifact: there is nothing else to add. It needs Java 11+, Selenium 4.50.0+ and an
Appium 3 or 4 server.

=== "Gradle"

    ```gradle
    dependencies {
        implementation 'io.appium:java-client:{{ client_version }}'
    }
    ```

=== "Maven"

    ```xml
    <dependency>
      <groupId>io.appium</groupId>
      <artifactId>java-client</artifactId>
      <version>{{ client_version }}</version>
    </dependency>
    ```

See [Installation](../getting-started/installation.md) for the Selenium dependencies. The driver needs no wrapper:
call the methods on the driver you already have.

## Find an Element by Image

`AppiumBy.image(String)` is a locator with the `-image` strategy. The template is a base64 string: read the file and
encode it yourself.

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

`ComparesImages` has three methods, each in two forms: `File` arguments, which the client reads and encodes, and
`byte[]` arguments, which must already be base64 encoded. Each takes an optional options object.

| Method | Server mode | Use it to |
|---|---|---|
| `getImagesSimilarity` | `getSimilarity` | Get a score of how much two images of the same size are alike. |
| `findImageOccurrence` | `matchTemplate` | Find a smaller image inside a bigger one. |
| `matchImagesFeatures` | `matchFeatures` | Match two images that may be rotated or scaled against each other. |

All three options classes have `withEnabledVisualization()`. With it, the result has `getVisualization()` (a base64
PNG as `byte[]`) and `storeVisualization(File)`. The options and results live in `io.appium.java_client.imagecomparison`.

### Similarity

```java
--8<-- "ImagesPluginSnippets.java:similarity"
```

### Occurrence of an Image

`withThreshold` sets the minimum match and `enableMultiple` returns all matches. `withMatchNeighbourThreshold` is the
pixel distance between matches that count as one (only with multiple matches). With `enableMultiple`, use
`getMultiple()` and the `getRect(index)` and `getScore(index)` variants; `hasMultiple()` tells which shape the result
has.

```java
--8<-- "ImagesPluginSnippets.java:occurrence"
```

### Matched Features

The options pick the OpenCV detector (`FeatureDetector`), the matching function (`MatchingFunction`) and the good
matches factor. The result has the count of matched points, the total count and the points and rectangles in both
images.

```java
--8<-- "ImagesPluginSnippets.java:features"
```

## Settings

The plugin has settings that tune the image search. Set them with the generic `setSetting` and `setSettings` of
`HasSettings` (see [Settings and Contexts](../concepts/settings-and-contexts.md)), using the `Setting` constants. The
defaults below are the ones of the server docs.

```java
--8<-- "ImagesPluginSnippets.java:settings"
```

| `Setting` constant | Setting | Server default |
|---|---|---|
| `IMAGE_MATCH_THRESHOLD` | `imageMatchThreshold`, from 0 to 1 | 0.4 |
| `FIX_IMAGE_FIND_SCREENSHOT_DIMENSIONS` | `fixImageFindScreenshotDims` | `true` |
| `FIX_IMAGE_TEMPLATE_SIZE` | `fixImageTemplateSize` | `false` |
| `FIX_IMAGE_TEMPLATE_SCALE` | `fixImageTemplateScale` | `false` |
| `DEFAULT_IMAGE_TEMPLATE_SCALE` | `defaultImageTemplateScale` | 1.0 |
| `CHECK_IMAGE_ELEMENT_STALENESS` | `checkForImageElementStaleness` | `true` |
| `UPDATE_IMAGE_ELEMENT_POSITION` | `autoUpdateImageElementPosition` | `false` |
| `IMAGE_ELEMENT_TAP_STRATEGY` | `imageElementTapStrategy`: `w3cActions` or `touchActions` | `w3cActions` |
| `GET_MATCHED_IMAGE_RESULT` | `getMatchedImageResult` | `false` |

What each setting does is described in the
[server docs](https://github.com/appium/appium/blob/master/packages/images-plugin/docs/find-by-image.md#related-settings).
The plugin also has the `imageMatchMethod` setting, which has no constant: pass its name to `setSetting`. Use
`touchActions` only if the driver cannot do W3C actions.

## Wait for the Screen to Change

`ScreenshotState` compares the screen now with a remembered screenshot, using the similarity score of the plugin. It
needs a `ComparesImages` (the driver) and a supplier of the current screenshot.

```java
--8<-- "ImagesPluginSnippets.java:state"
```

`verifyChanged(timeout, minScore)` returns when the score drops below `minScore`, `verifyNotChanged` when it is at least
`minScore`. On a timeout they throw `ScreenshotState.ScreenshotComparisonTimeout`, which has the last score
(`getCurrentScore()`). The interval between the comparisons is 500 ms, `setComparisonInterval` changes it. Calling a
`verify*` method before `remember()` throws `ScreenshotState.ScreenshotComparisonError`.

## What the Server Needs

- The plugin installed and enabled (`--use-plugins=images`). A local server started from Java gets the flag through
  `.withArgument(GeneralServerFlag.USE_PLUGINS, "images")` on the `AppiumServiceBuilder`.
- OpenCV on the server side: the plugin depends on the `@appium/opencv` package.
- A driver that can take screenshots for the element search, because the plugin matches the template against a
  screenshot of the screen.
- No `--allow-insecure` flag. The plugin adds the `compare_images` route and the `-image` strategy; it does not need an
  insecure feature.

## Limitations

- Image elements support the few commands listed above; the rest of the element API does not work on them.
- The `byte[]` methods expect base64 data, not raw image bytes.
- Without the plugin the server has neither the `compare_images` route nor the `-image` strategy, so these calls fail.

## See Also

- [Image comparison](https://github.com/appium/appium/blob/master/packages/images-plugin/docs/image-comparison.md) and
  [find by image](https://github.com/appium/appium/blob/master/packages/images-plugin/docs/find-by-image.md) in the
  plugin docs
- [Settings and Contexts](../concepts/settings-and-contexts.md)
- [Local Appium server](../The-starting-of-an-app-using-Appium-node-server-started-programmatically.md)
- [Storage plugin](storage.md), [Execute driver plugin](execute-driver.md)
