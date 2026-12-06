# Reporting an Issue

The Appium Java client is a thin layer: it sends WebDriver requests to the Appium server and reads the responses. Many
problems are in the server or in a driver, so find the right place first.

## Where to Report

| The problem | Report it in |
|---|---|
| A missing or wrong method, option, class or documentation of the Java client, or a crash in it | [appium/java-client](https://github.com/appium/java-client/issues) |
| The server returns an error, or the app or the device behaves wrongly | The repository of the driver: [UiAutomator2](https://github.com/appium/appium-uiautomator2-driver), [Espresso](https://github.com/appium/appium-espresso-driver), [XCUITest](https://github.com/appium/appium-xcuitest-driver), [Mac2](https://github.com/appium/appium-mac2-driver) and so on. The [Appium issues](https://github.com/appium/appium/issues) are for the server itself |
| A question on how to use Appium | The [Appium discussions](https://github.com/appium/appium/discussions) |

Search the open and closed issues of the repository first: the problem may be reported or fixed already. If a
newer version of the client exists, try it.

A feature request describes the use case and the way the feature should work.

## What a Good Report Has

[ISSUE_TEMPLATE.md](https://github.com/appium/java-client/blob/master/ISSUE_TEMPLATE.md) is filled in when you open the
issue. It asks for:

- **Description.** What you expect and what happens instead, in a few sentences.
- **Environment.** The version of `io.appium:java-client` (and of `java-client-selenium-bridge` if you use it) or the git
  revision, Java, Selenium, the Appium server and the driver (`appium driver list --installed`), the OS that runs the
  server, the platform under test and whether it is a real device or an emulator or a simulator.
- **Code to reproduce.** The smallest piece of code that shows the problem, and the capabilities or options of the
  session. A report that can be run is fixed faster.
- **Stack trace.** The full trace of the Java exception.
- **Appium logs.** The full server log of the failed session, as a [gist](https://gist.github.com) or a file. Do not paste
  it into the description, it makes the issue unreadable.

Put long code and logs into gists or attach them as files. Use [Markdown](https://docs.github.com/en/get-started/writing-on-github)
to format the text.

!!! note
    An issue that cannot be read or reproduced, and whose author does not answer the questions of the maintainers, is
    closed after some time.
