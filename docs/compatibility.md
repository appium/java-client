# Compatibility

## Java, Selenium and Appium

The client needs Java 11 or newer. It depends on `selenium-api` with an open range, so it works with the Selenium 4
versions listed below and newer 4.x versions that keep the API.

| Appium Java Client | Selenium client | Appium server |
|---|---|---|
| `11.x` | `4.50.0` and newer 4.x | 3 and 4 |

The beta of version 12 has its own [documentation](https://appium.github.io/java-client/beta/).

A major release of the client guarantees support only for the Appium server API of the major server version that is
current at the time of the release and of the previous major version. Endpoints and commands that were removed or
deprecated in the server earlier may not be supported anymore. For example, if Appium 4 is the current version, the
API that existed in Appium 2 and was removed or deprecated in Appium 3 is not guaranteed to work.

The requirements of a platform (Xcode, the Android SDK, ...) are those of its Appium driver, see the
[Appium driver docs](https://appium.io/docs/en/latest/ecosystem/drivers/).

## Selenium Versions of the Older Majors

| Appium Java Client | Selenium client |
|---|---|
| `11.0.0`, `11.1.0` | `4.50.0` |
| `10.1.1` | `4.42.0`, `4.43.0`, `4.44.0`, `4.45.0`, `4.46.0`, `4.47.0`, `4.48.0`, `4.49.0` |
| `10.1.0` | `4.40.0`, `4.41.0` |
| `10.0.0` | `4.35.0`, `4.36.0`, `4.37.0`, `4.38.0`, `4.39.0` |
| `9.5.0` | `4.34.0` |
| `9.4.0` | `4.26.0`, `4.27.0`, `4.28.0`, `4.28.1`, `4.29.0`, `4.30.0`, `4.31.0`, `4.32.0`, `4.33.0` |
| `9.2.1`(known issues: appium/java-client#2145, appium/java-client#2146), `9.2.2`, `9.2.3`, `9.3.0` | `4.19.0`, `4.19.1`, `4.20.0`, `4.21.0`, `4.22.0`, `4.23.0`, `4.23.1`, `4.24.0`, `4.25.0`, `4.26.0`, `4.27.0` |
| `9.1.0`, `9.2.0` | `4.17.0`, `4.18.0`, `4.18.1` |
| `9.0.0` | `4.14.1`, `4.15.0`, `4.16.0` (partially [corrupted](https://github.com/SeleniumHQ/selenium/issues/13256)), `4.16.1` |
| N/A | `4.14.0` |
| `8.5.0`, `8.5.1`, `8.6.0` | `4.9.1`, `4.10.0`, `4.11.0`, `4.12.0`, `4.12.1` (known issue: appium/java-client#2004), `4.13.0` |
| `8.4.0` | `4.8.2`, `4.8.3`, `4.9.0` |
| `8.3.0` | `4.7.0`, `4.7.1`, `4.7.2`, `4.8.0`, `4.8.1` |
| `8.2.1` | `4.5.0`, `4.5.1`, `4.5.2`, `4.5.3`, `4.6.0` |

### Why Is It So Complicated?

Selenium client does not follow [Semantic Versioning](https://semver.org/), so breaking changes might be introduced
even in patches, which requires the Appium team to update the Java client in response.

### How to Pin Selenium Dependencies?

Appium Java Client declares Selenium dependencies using an open version range which is handled differently by different
build tools. Sometimes users may want to pin used Selenium dependencies for [various reasons](https://github.com/appium/java-client/issues/1823).
Follow the [Transitive dependencies](transitive-dependencies-management.md) page for more information about
establishing a fixed Selenium version for your Java test framework.
