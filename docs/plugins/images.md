# Images plugin

Client of the [Appium images plugin](https://github.com/appium/appium/tree/master/packages/images-plugin) for the image comparison and the image locators.

| | |
|---|---|
| Artifact | `io.appium:images-plugin` |
| Packages | `io.appium.java_client.plugins.images` and its subpackages |
| Java module name | `io.appium.java_client.plugins.images` |
| Core | `io.appium:java-client` 12 (the artifact declares the range it works with) |
| API reference | [Javadoc](https://www.javadoc.io/doc/io.appium/images-plugin) |

The module has its own version line and its own releases (tags `images-plugin-v<version>`), independent of
`java-client`. Its releases are listed on the
[GitHub releases](https://github.com/appium/java-client/releases?q=images-plugin) page.

## Setup

```gradle
dependencies {
    implementation('io.appium:images-plugin:X.Y.Z')
}
```

The artifact brings `java-client` with it. To pick the core version yourself, add the dependency on it, as long as
it is inside the range of the plugin.

## Usage

```java
var images = new ImagesPlugin<>(driver);
var similarity = images.getImagesSimilarity(first, second);
images.driver().findElement(ImagesBy.image(template)).click();
```

## Notes

- The plugin must be enabled on the server (`--use-plugins=images`).
- `AppiumDriver` does not implement the image methods any more: wrap the driver with `ImagesPlugin`, or implement
  `ComparesImages` on your own driver class and register `ImagesCommands.COMMANDS` in its constructor.
- It brings `ImagesBy` (the `-image` locator strategy) and `ImagesSetting` (the `image*` settings); see the
  [v11 to v12 migration guide](../v11-to-v12-migration-guide.md#the-plugins).
