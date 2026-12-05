Appium Java client has facilities which components to [Page Object](https://github.com/SeleniumHQ/selenium/wiki/PageObjects) design pattern and [Selenium PageFactory](https://github.com/SeleniumHQ/selenium/wiki/PageFactory).

> **Migrating from Selenium's page factory**: `@FindBy`, `@FindBys`, `@FindAll`, `@CacheLookup`, `PageFactory` and
> the related classes are now provided by the `io.appium.java_client.support` package (same names and attributes as
> `org.openqa.selenium.support`), because Appium Java Client does not depend on `selenium-support` anymore.
> Replace the `org.openqa.selenium.support` imports with `io.appium.java_client.support` ones.
> Page objects that still use Selenium's `@FindBy`, `@FindBys`, `@FindAll` and `@CacheLookup` keep working with
> `AppiumFieldDecorator` as long as `selenium-support` is on your classpath.
> `PageFactory.initElements(driver, page)` shortcuts that rely on Selenium's own decorator are not provided,
> use `PageFactory.initElements(new AppiumFieldDecorator(driver), page)` instead.


# WebElement/list of WebElement field can be populated by default:
```java
import org.openqa.selenium.WebElement;
import io.appium.java_client.support.FindBy;
...

@FindBy(someStrategy) //for browser or web view html UI 
//also for mobile native applications when other locator strategies are not defined
WebElement someElement;

@FindBy(someStrategy) //for browser or web view html UI 
//also for mobile native applications when other locator strategies are not defined
List<WebElement> someElements;
```

# If there is need to use convenient locators for mobile native applications then the following is available:

```java
import io.appium.java_client.drivers.uiautomator2.AndroidElement;
import org.openqa.selenium.remote.RemoteWebElement;
import io.appium.java_client.pagefactory.*;
import io.appium.java_client.drivers.xcuitest.IOSElement;
import io.appium.java_client.drivers.uiautomator2.pagefactory.*;
import io.appium.java_client.drivers.xcuitest.pagefactory.*;

@UiAutomator2FindBy(someStrategy) //for Android UI when Android UI automator is used
AndroidElement someElement;

@UiAutomator2FindBy(someStrategy) //for Android UI when Android UI automator is used
List<AndroidElement> someElements;

@SelendroidFindBy(someStrategy) //for Android UI when Selendroid automation is used
RemoteWebElement someElement;

@SelendroidFindBy(someStrategy) //for Android UI when Selendroid automation is used
List<RemoteWebElement> someElements;

@XCUITestFindBy(someStrategy) //for iOS native UI
IOSElement someElement;

@XCUITestFindBy(someStrategy) //for iOS native UI
List<IOSElement> someElements;
```

# The example for the crossplatform mobile native testing

```java
import io.appium.java_client.pagefactory.*;
import io.appium.java_client.drivers.uiautomator2.pagefactory.*;
import io.appium.java_client.drivers.xcuitest.pagefactory.*;

@UiAutomator2FindBy(someStrategy) 
@XCUITestFindBy(someStrategy) 
WebElement someElement;

@UiAutomator2FindBy(someStrategy) //for the crossplatform mobile native
@XCUITestFindBy(someStrategy) //testing
List<WebElement> someElements;
```

# The fully cross platform example

```java
import org.openqa.selenium.remote.RemoteWebElement;
import io.appium.java_client.pagefactory.*;
import io.appium.java_client.drivers.uiautomator2.pagefactory.*;
import io.appium.java_client.drivers.xcuitest.pagefactory.*;
import io.appium.java_client.support.FindBy;

//the fully cross platform example
@FindBy(someStrategy) //for browser or web view html UI
@UiAutomator2FindBy(someStrategy) //for Android native UI 
@XCUITestFindBy(someStrategy)  //for iOS native UI 
RemoteWebElement someElement;

//the fully cross platform example
@FindBy(someStrategy)
@UiAutomator2FindBy(someStrategy) //for Android native UI 
@XCUITestFindBy(someStrategy)  //for iOS native UI 
List<RemoteWebElement> someElements;
```

# Also it is possible to define chained or any possible locators.

## - Chained

```java
import org.openqa.selenium.remote.RemoteWebElement;
import io.appium.java_client.pagefactory.*;
import io.appium.java_client.drivers.uiautomator2.pagefactory.*;
import io.appium.java_client.drivers.xcuitest.pagefactory.*;
import io.appium.java_client.support.FindBys;
import io.appium.java_client.support.FindBy;

@FindBys({@FindBy(someStrategy1), @FindBy(someStrategy2)}) 
@UiAutomator2FindBy(someStrategy1) @UiAutomator2FindBy(someStrategy2)
@XCUITestFindBy(someStrategy1) @XCUITestFindBy(someStrategy2) 
RemoteWebElement someElement;

@FindBys({@FindBy(someStrategy1), @FindBy(someStrategy2)}) 
@UiAutomator2FindBy(someStrategy1) @UiAutomator2FindBy(someStrategy2)
@XCUITestFindBy(someStrategy1) @XCUITestFindBy(someStrategy2)
List<RemoteWebElement> someElements;
```

or 

```java
import org.openqa.selenium.remote.RemoteWebElement;
import io.appium.java_client.pagefactory.*;
import io.appium.java_client.drivers.uiautomator2.pagefactory.*;
import io.appium.java_client.drivers.xcuitest.pagefactory.*;
import io.appium.java_client.support.FindBys;
import io.appium.java_client.support.FindBy;

import static io.appium.java_client.pagefactory.LocatorGroupStrategy.CHAIN;

@UiAutomator2HowToUseLocators(CHAIN) @XCUITestHowToUseLocators(CHAIN)
@FindBys({@FindBy(someStrategy1), @FindBy(someStrategy2)}) 
@UiAutomator2FindBy(someStrategy1) @UiAutomator2FindBy(someStrategy2)
@XCUITestFindBy(someStrategy1) @XCUITestFindBy(someStrategy2) 
RemoteWebElement someElement;

@UiAutomator2HowToUseLocators(CHAIN) @XCUITestHowToUseLocators(CHAIN)
@FindBys({@FindBy(someStrategy1), @FindBy(someStrategy2)}) 
@UiAutomator2FindBy(someStrategy1) @UiAutomator2FindBy(someStrategy2)
@XCUITestFindBy(someStrategy1) @XCUITestFindBy(someStrategy2)
List<RemoteWebElement> someElements;
```

## - Any possible

```java
import org.openqa.selenium.remote.RemoteWebElement;
import io.appium.java_client.pagefactory.*;
import io.appium.java_client.drivers.uiautomator2.pagefactory.*;
import io.appium.java_client.drivers.xcuitest.pagefactory.*;
import io.appium.java_client.support.FindBy;
import io.appium.java_client.support.FindAll;

import static io.appium.java_client.pagefactory.LocatorGroupStrategy.ALL_POSSIBLE;

@UiAutomator2HowToUseLocators(ALL_POSSIBLE) @XCUITestHowToUseLocators(ALL_POSSIBLE)
@FindAll{@FindBy(someStrategy1), @FindBy(someStrategy2)}) 
@UiAutomator2FindBy(someStrategy1) @UiAutomator2FindBy(someStrategy2) 
@XCUITestFindBy(someStrategy1) @XCUITestFindBy(someStrategy2) 
RemoteWebElement someElement;

@UiAutomator2HowToUseLocators(ALL_POSSIBLE) @XCUITestHowToUseLocators(ALL_POSSIBLE)
@FindAll({@FindBy(someStrategy1), @FindBy(someStrategy2)}) 
@UiAutomator2FindBy(someStrategy1) @UiAutomator2FindBy(someStrategy2)
@XCUITestFindBy(someStrategy1) @XCUITestFindBy(someStrategy2)
List<RemoteWebElement> someElements;
```

## Also possible combined variants for target platforms: 

```java
import org.openqa.selenium.remote.RemoteWebElement;
import io.appium.java_client.pagefactory.*;
import io.appium.java_client.drivers.uiautomator2.pagefactory.*;
import io.appium.java_client.drivers.xcuitest.pagefactory.*;
import io.appium.java_client.support.FindBy;
import io.appium.java_client.support.FindAll;

import static io.appium.java_client.pagefactory.LocatorGroupStrategy.CHAIN;
import static io.appium.java_client.pagefactory.LocatorGroupStrategy.ALL_POSSIBLE;

@UiAutomator2HowToUseLocators(CHAIN) @XCUITestHowToUseLocators(ALL_POSSIBLE)
@FindAll{@FindBy(someStrategy1), @FindBy(someStrategy2)}) 
@UiAutomator2FindBy(someStrategy1) @UiAutomator2FindBy(someStrategy2) 
@XCUITestFindBy(someStrategy1) @XCUITestFindBy(someStrategy2) 
RemoteWebElement someElement;

@UiAutomator2HowToUseLocators(CHAIN) @XCUITestHowToUseLocators(ALL_POSSIBLE)
@FindAll({@FindBy(someStrategy1), @FindBy(someStrategy2)}) 
@UiAutomator2FindBy(someStrategy1) @UiAutomator2FindBy(someStrategy2)
@XCUITestFindBy(someStrategy1) @XCUITestFindBy(someStrategy2)
List<RemoteWebElement> someElements;
``` 

or 

```java
import org.openqa.selenium.remote.RemoteWebElement;
import io.appium.java_client.pagefactory.*;
import io.appium.java_client.drivers.uiautomator2.pagefactory.*;
import io.appium.java_client.drivers.xcuitest.pagefactory.*;
import io.appium.java_client.support.FindBy;
import io.appium.java_client.support.FindAll;

import static io.appium.java_client.pagefactory.LocatorGroupStrategy.ALL_POSSIBLE;

@XCUITestHowToUseLocators(ALL_POSSIBLE)
@FindAll{@FindBy(someStrategy1), @FindBy(someStrategy2)}) 
@UiAutomator2FindBy(someStrategy1) @UiAutomator2FindBy(someStrategy2) //this is the chain 
//by default
@XCUITestFindBy(someStrategy1) @XCUITestFindBy(someStrategy2) 
RemoteWebElement someElement;

@XCUITestHowToUseLocators(ALL_POSSIBLE)
@FindAll({@FindBy(someStrategy1), @FindBy(someStrategy2)}) 
@UiAutomator2FindBy(someStrategy1) @UiAutomator2FindBy(someStrategy2) //this is the chain 
//by default
@XCUITestFindBy(someStrategy1) @XCUITestFindBy(someStrategy2)
List<RemoteWebElement> someElements;
``` 

## Mixed chain/any locator strategy

Some locator-element could not be defined certainly sometimes. It may be defined as one of possible variants/chained locator.
If the using of _xpath_ is not convenient for some reasons so there are possible use cases

### the chained searching 

```java
import org.openqa.selenium.remote.RemoteWebElement;
import io.appium.java_client.pagefactory.*;
import io.appium.java_client.drivers.uiautomator2.pagefactory.*;
import io.appium.java_client.drivers.xcuitest.pagefactory.*;
import io.appium.java_client.support.FindBys;
import io.appium.java_client.support.FindBy;

//it is necessary to define priorities at this case. The lower number means the higher priority.
//The default value is 0 (the highest priority)
@XCUITestFindBy(someStrategy1)
@iOSFindAll(value = {@XCUITestBy(subloctor1), @XCUITestBy(subloctor1)}, priority = 1) //it means that the chained searching contains
//the searching by all possible locators as the element of the chain
@XCUITestFindBy(someStrategy2, priority = 2) 
@XCUITestFindBy(someStrategy3, priority = 3) 
RemoteWebElement someElement;


@XCUITestFindBy(someStrategy1)
@iOSFindAll(value = {@XCUITestBy(subloctor1), @XCUITestBy(subloctor1)}, priority = 1) //it means that the chained searching contains
//the searching by all possible locators as the element of the chain
@XCUITestFindBy(someStrategy2, priority = 2) 
@XCUITestFindBy(someStrategy3, priority = 3) 
List<RemoteWebElement> someElements;
```

### all possible

```java
import org.openqa.selenium.remote.RemoteWebElement;
import io.appium.java_client.pagefactory.*;
import io.appium.java_client.drivers.uiautomator2.pagefactory.*;
import io.appium.java_client.drivers.xcuitest.pagefactory.*;
import io.appium.java_client.support.FindBys;
import io.appium.java_client.support.FindBy;

//it is not necessary to define priorities at this case. But it can manage the searching.
//The lower number means the higher priority.
//The default value is 0 (the highest priority)
@XCUITestHowToUseLocators(ALL_POSSIBLE)
@XCUITestFindBy(someStrategy1)
@XCUITestFindBys(value = {@XCUITestBy(subloctor1), @XCUITestBy(subloctor1)}, priority = 1) //it means that the searching by all possible locators
// contains the searching by chained locator as one of all possible variants
@XCUITestFindBy(someStrategy2, priority = 2) 
@XCUITestFindBy(someStrategy3, priority = 3) 
RemoteWebElement someElement;



@XCUITestHowToUseLocators(ALL_POSSIBLE)
@XCUITestFindBy(someStrategy1)
@XCUITestFindBys(value = {@XCUITestBy(subloctor1), @XCUITestBy(subloctor1)}, priority = 1) //it means that the searching by all possible locators
// contains the searching by chained locator as one of all possible variants
@XCUITestFindBy(someStrategy2, priority = 2) 
@XCUITestFindBy(someStrategy3, priority = 3) 
List<RemoteWebElement> someElements;
```

# Appium Java client is integrated with Selenium PageFactory by AppiumFieldDecorator. 

The native locator annotations (`@UiAutomator2FindBy`, `@XCUITestFindBy`, ...), the widget override and `LocatorGroupStrategy` annotations belong to the driver. `AppiumFieldDecorator` takes them from the driver that implements `HasNativeLocators` (`UiAutomator2Driver`, `EspressoDriver`, `XCUITestDriver` and `WincoreDriver` do; each has its own annotation family, for example `@EspressoFindBy`). A custom driver returns its own `NativeLocators` (annotations and locator strategies), or you pass them explicitly: `new AppiumFieldDecorator(context, duration, strategy, nativeLocators)`. Drivers without native annotations (`SafariDriver`, `GeckoDriver`, `ChromiumDriver`, `Mac2Driver`) register none, so their page objects may carry other drivers' annotations silently. For a context that does not implement `HasNativeLocators` (a plain `AppiumDriver` or `RemoteWebDriver`), a warning names every field whose driver annotation is ignored.


Object fields are populated as below: 

- 
```java
import io.appium.java_client.pagefactory.*;
import io.appium.java_client.drivers.uiautomator2.pagefactory.*;
import io.appium.java_client.drivers.xcuitest.pagefactory.*;
import io.appium.java_client.support.PageFactory;

PageFactory.initElements(new AppiumFieldDecorator(searchContext 
              /*searchContext is a WebDriver or WebElement
              instance */), 
              pageObject //an instance of PageObject.class
);
```

-
```java
import io.appium.java_client.pagefactory.*;
import io.appium.java_client.drivers.uiautomator2.pagefactory.*;
import io.appium.java_client.drivers.xcuitest.pagefactory.*;
import io.appium.java_client.support.PageFactory;
import java.util.concurrent.TimeUnit;

PageFactory.initElements(new AppiumFieldDecorator(searchContext, 
              /*searchContext is a WebDriver or WebElement
              instance */
	    15, //default implicit waiting timeout for all strategies
		TimeUnit.SECONDS), 
			pageObject //an instance of PageObject.class
);
```

- 
```java
import io.appium.java_client.pagefactory.*;
import io.appium.java_client.drivers.uiautomator2.pagefactory.*;
import io.appium.java_client.drivers.xcuitest.pagefactory.*;
import io.appium.java_client.support.PageFactory;
import java.util.concurrent.TimeUnit;

PageFactory.initElements(new AppiumFieldDecorator(searchContext, 
              /*searchContext is a WebDriver or WebElement
              instance */
	    new TimeOutDuration(15, //default implicit waiting timeout for all strategies
		TimeUnit.SECONDS)), 
			pageObject //an instance of PageObject.class
);
```

- To change the default `LocatorGroupStrategy` (for example to `LocatorGroupStrategy.ALL_POSSIBLE`) for all fields that do not declare their own `@UiAutomator2HowToUseLocators`/`@XCUITestHowToUseLocators` (supported since Appium Java Client 11.1.0):
```java
import io.appium.java_client.pagefactory.*;
import io.appium.java_client.drivers.uiautomator2.pagefactory.*;
import io.appium.java_client.drivers.xcuitest.pagefactory.*;
import io.appium.java_client.support.PageFactory;
import java.time.Duration;
import static io.appium.java_client.pagefactory.LocatorGroupStrategy.ALL_POSSIBLE;

PageFactory.initElements(
    new AppiumFieldDecorator(searchContext, Duration.ofSeconds(15), ALL_POSSIBLE),
    pageObject
);
// Or with the default waiting timeout:
PageFactory.initElements(
    new AppiumFieldDecorator(searchContext, ALL_POSSIBLE),
    pageObject
);
```
You can also annotate a page object or `Widget` class (or a superclass, enclosing class, or interface) with `@UiAutomator2HowToUseLocators(ALL_POSSIBLE)` or `@XCUITestHowToUseLocators(ALL_POSSIBLE)`. Precedence order is: field-level annotation > widget class annotation > page/declaring class annotation (including superclasses, interfaces, and enclosing classes) > the `defaultLocatorGroupStrategy` passed to `AppiumFieldDecorator` > `LocatorGroupStrategy.CHAIN`. Each driver has its own annotation, so the strategy of one platform does not affect the others.

If time of the waiting for elements differs from usual (longer, or shorter when element is needed only for quick checkings/assertions) then 

```java
import io.appium.java_client.pagefactory.*;
import io.appium.java_client.drivers.uiautomator2.pagefactory.*;
import io.appium.java_client.drivers.xcuitest.pagefactory.*;
import java.time.temporal.ChronoUnit;

@WithTimeout(timeOut = yourTime, chronoUnit = yourTimeUnit)
RemoteWebElement someElement;

@WithTimeout(timeOut = yourTime, chronoUnit = yourTimeUnit)
List<RemoteWebElement> someElements;
```

# The additional feature.

## The simple example 
Let's imagine that the task is to check an Android client of the [https://www.rottentomatoes.com](https://www.rottentomatoes.com/). Let it be like a picture below
 
![](https://cloud.githubusercontent.com/assets/4927589/11120641/51c1fda8-8962-11e5-8b17-323b5f236fce.png) Lets imagine that it is only a part of the screen. 

A typical page object could look like: 

```java
public class RottenTomatoesScreen {
    //convenient locator  
    private List<AndroidElement> titles;
 
    //convenient locator  
    private List<AndroidElement> scores;

    //convenient locator  
    private List<AndroidElement> castings;
    //element declaration goes on 

    public String getMovieCount(){
       //.......
    }  

    public String getTitle(params){
       //.......
    }  

    public String getScore(params){
      //.......
    }  

    public String getCasting(params){
      //.......
    } 

    public void openMovieInfo(params){
      //.......
    } 

    //method declaration goes on 
}
```

The description above can be decomposed. Let's work it out! 

Firstly a Movie-widget could be described this way: 

```java
import io.appium.java_client.pagefactory.Widget;
import org.openqa.selenium.WebElement;

public class Movie extends Widget{
   protected Movie(WebElement element) {
        super(element);
   }
    
   //convenient locator  
   private AndroidElement title;
 
   //convenient locator  
   private AndroidElement score;

   //convenient locator  
   private AndroidElement casting;

   public String getTitle(params){
       //.......
   }  

   public String getScore(params){
      //.......
   }  

   public String getCasting(params){
      //.......
   } 

   public void openMovieInfo(params){
       ((AndroidElement) getWrappedElement()).tap(1, 1500);
   } 
    
}
```

So, now page object looks 

```java
public class RottenTomatoesScreen {

     @UiAutomator2FindBy(a locator which convenient to find a single movie-root - element)
     private List<Movie> movies;

      //element declaration goes on 

     public String getMovieCount(){
        return movies.size();
     }  

     public Movie getMovie(int index){
        //any interaction with sub-elements of a movie-element
        //will be performed outside of the page-object instance 
        return movie.get(index);
     }
     //method declaration goes on 
}
```

### Ok. What if Movie-class is reused and a wrapped root element is usually found by the same locator?

Then
```java
//the class is annotated !!!
@UiAutomator2FindBy(a locator which convenient to find a single movie-root - element)
public class Movie extends Widget{
...
}

```
and

```java
public class RottenTomatoesScreen {
     //!!! locator is not necessary at this case
     private List<Movie> movies;
...
}
```

### Ok. What if movie list is not a whole screen? E.g. we want to describe it as a widget with nested movies.  

Then: 

```java
//with the usual locator or without it
public class Movies extends Widget{

    //with a custom locator or without it
    private List<Movie> movies;
...
}
```

and 

```java
public class RottenTomatoesScreen {

    //with a custom locator or without it
    Movies movies;
...
}
```

### Good! How to poputate all these fields? 

As usual:

```java
RottenTomatoesScreen screen = new RottenTomatoesScreen();
PageFactory.initElements(new AppiumFieldDecorator(searchContext /*WebDriver or WebElement
              instance */), screen);
```


## Specification

A class which describes a widget or group of elements should extend 

```java
io.appium.java_client.pagefactory.Widget;
```

Any widget/group of elements can be described it terms of sub-elements or nested sub-widgets.  
Appium-specific annotations are used for this purpose. 

### Any class which describes the real widget or group of elements can be annotated

That means that when the same "widget" is used frequently and any root element of this can be found by the same locator then user can 

```java
@FindBy(relevant locator) //how to find a root element
public class UsersWidget extends Widget{

  @FindBy(relevant locator) //this element will be found 
  //using the root element
  WebElement subElement1;

  @FindBy(relevant locator) //this element will be found 
  //using the root element
  WebElement subElement2;

  @FindBy(relevant locator) //a root element 
  //of this widget is the sub-element which 
  //will be found from top-element
  UsersWidget subWidget;

  //and so on..   
}
```

and then it is enough

```java
  //above is the other field declaration

  UsersWidget widget;

  //below is the other field/method declaration
```

If the widget really should be found using an another locator then 

```java
  //above is the other field declaration
  @FindBy(another relevant locator) //this locator overrides 
  //the declared in the using class
  UsersWidget widget;

  //below is the other field/method declaration
```

### Ok. What should users do if they want to implement a subclass which describes a similar group of elements for the same platform?

There is nothing special. 

```java
@FindBy(relevant locator) //how to find a root element
public class UsersWidget extends Widget{
... 
}

```
```java
//at this case the root element will be found by the locator
//which is declared in superclass
public class UsersOverriddenWidget extends UsersWidget {
... 
}
```

and 

```java
@FindBy(relevant locator2) //this locator overrides 
//all locators declared in superclasses
public class UsersOverriddenWidget2 extends UsersWidget {
... 
}
```

### Is it possible to reuse "widgets" in crossplatform testing? 

If there is no special details of interaction with an application browser version and/or versions for different mobile OS's then 


```java
@FindBy(relevant locator for browser/webview html or by default) 
@UiAutomator2FindBy(relevant locator for Android UI automator)
@XCUITestFindBy(relevant locator for iOS UI automation)
public class UsersWidget extends Widget {

  @FindBy(relevant locator for browser/webview html or by default) 
  @UiAutomator2FindBy(relevant locator for Android UI automator)
  @XCUITestFindBy(relevant locator for iOS UI automation)
  RemoteWebElement subElement1;

  @FindBy(relevant locator for browser/webview html or by default) 
  @UiAutomator2FindBy(relevant locator for Android UI automator)
  @XCUITestFindBy(relevant locator for iOS UI automation)
  RemoteWebElement subElement2;

  //overrides a html/default
  //locator declared in the used class
  @FindBy(relevant locator for browser/webview html or by default) 
  //overrides an Android UI automator
  //locator declared in the used class
  @UiAutomator2FindBy(relevant locator for Android UI automator) 
  //overrides an iOS UI automation
  //locator declared in the using class 
  @XCUITestFindBy(relevant locator for iOS UI automation)   
  UsersWidget subWidget;

  //and so on..   
}
```

### What if interaction with a "widget" has special details for each used platform, but the same at high-level

Then it is possible 

```java
public /*abstract*/ class DefaultAbstractUsersWidget extends Widget{

}
```

and 

```java
@FindBy(locator)
public class UsersWidgetForHtml extends DefaultAbstractUsersWidget {

}
```

and 

```java
@UiAutomator2FindBy(locator)
public class UsersWidgetForAndroid extends DefaultAbstractUsersWidget {

}
```

and even

```java
@XCUITestFindBy(locator)
public class UsersWidgetForIOS extends DefaultAbstractUsersWidget {

}
```

and then 


```java
  import io.appium.java_client.pagefactory.OverrideWidget;
  import io.appium.java_client.drivers.uiautomator2.pagefactory.UiAutomator2OverrideWidget;
  import io.appium.java_client.drivers.xcuitest.pagefactory.XCUITestOverrideWidget;
  ...
  
  //above is the other field declaration
  @OverrideWidget(html = UsersWidgetForHtml.class)
  @UiAutomator2OverrideWidget(UsersWidgetForAndroid.class)
  @XCUITestOverrideWidget(UsersWidgetForIOS .class)
  DefaultAbstractUsersWidget widget;

  //below is the other field/method declaration
```

This use case has some restrictions;

- All classes which are declared by the OverrideWidget annotation should be subclasses of the class declared by the field, or implementations of the interface declared by the field

- All classes which are declared by the OverrideWidget should not be abstract. If a declared class is overridden partially like 

```java
  //above is the other field declaration

  @XCUITestOverrideWidget(UsersWidgetForIOS .class)
  DefaultUsersWidget widget; //lets assume that there are differences of 
  //interaction with iOS and by default we use DefaultUsersWidget.
  //Then DefaultUsersWidget should not be abstract too.
  //

  //below is the other field/method declaration
```

The field may be an interface implemented by those classes. Each class named by `@OverrideWidget` or by the override annotation of a driver must extend `Widget` and implement the interface. The interface must be public. Creation succeeds when this library's class loader can see that interface, or when the interface's class loader can see this library. A package-private or protected interface, and loaders that cannot see either way, fail with `IllegalArgumentException` instead of a linkage error. A content type that is left as the default cannot be instantiated, so name a class for every content type the field is used with:

```java
public interface UsersWidget {
    void doWork();
}

@FindBy(id = "users")
@OverrideWidget(html = HtmlUsersWidget.class)
  @UiAutomator2OverrideWidget(AndroidUsersWidget.class)
  @XCUITestOverrideWidget(IosUsersWidget.class)
UsersWidget widget;
```

- for now it is not possible to 
  
```java
  import io.appium.java_client.pagefactory.OverrideWidget;
  import io.appium.java_client.drivers.uiautomator2.pagefactory.UiAutomator2OverrideWidget;
  import io.appium.java_client.drivers.xcuitest.pagefactory.XCUITestOverrideWidget;
  ...
  
  //above is the other field declaration
  @OverrideWidget(html = UsersWidgetForHtml.class)
  @UiAutomator2OverrideWidget(UsersWidgetForAndroid.class)
  @XCUITestOverrideWidget(UsersWidgetForIOS .class)
  DefaultAbstractUsersWidget widget;

  //below is the other field/method declaration

  //user's code
  ((UsersWidgetForAndroid) widget).doSpecialWorkForAndroing()
```

The workaround: 

```java
  import io.appium.java_client.pagefactory.OverrideWidget;
  import io.appium.java_client.drivers.uiautomator2.pagefactory.UiAutomator2OverrideWidget;
  import io.appium.java_client.drivers.xcuitest.pagefactory.XCUITestOverrideWidget;
  ...
  
  //above is the other field declaration
  @OverrideWidget(html = UsersWidgetForHtml.class)
  @UiAutomator2OverrideWidget(UsersWidgetForAndroid.class)
  @XCUITestOverrideWidget(UsersWidgetForIOS .class)
  DefaultAbstractUsersWidget widget;

  //below is the other field/method declaration

  //user's code
  ((UsersWidgetForAndroid) widget.getSelfReference()).doSpecialWorkForAndroing()
```

### Good! What about widget lists?

All that has been mentioned above is true for "widget" lists. 

### One more restriction

It is strongly recommended to implement  each subclass of __io.appium.java_client.pagefactory.Widget__ with this constructor

```java
   public /*or any other available modifier*/ WidgetSubclass(WebElement element) {
       super(element);
   }
```

## Custom locator annotations

You can define custom `@FindBy`-style locator annotations by meta-annotating your annotation with `@io.appium.java_client.support.PageFactoryFinder` and providing an `AbstractFindByBuilder<T>` implementation:

```java
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.TYPE})
@PageFactoryFinder(DataTestIdBuilder.class)
public @interface DataTestId {
    String value() default "";
}

public class DataTestIdBuilder extends AbstractFindByBuilder<DataTestId> {
    @Override
    public By buildIt(DataTestId annotation, @Nullable Field field) {
        String id = annotation.value().isEmpty() && field != null
                ? field.getName()
                : annotation.value();
        return By.cssSelector("[data-testid='" + id.replace("'", "\\'") + "']");
    }
}
```

### Builder contract

- The builder class referenced by `@PageFactoryFinder` must provide a zero-argument constructor (it does not have to be `public`; the page factory instantiates it reflectively).
- `buildIt(annotation, field)` receives the decorated `Field` when applied to a field, or `null` when resolving a class-level annotation on a `Widget` class.
- Returning `null` from `buildIt` falls back to default lookup resolution (using `ByIdOrName` based on the field or widget class name).
- Only annotations meta-annotated with `io.appium.java_client.support.PageFactoryFinder` are resolved; legacy `org.openqa.selenium.support.PageFactoryFinder` annotations are ignored.

### Combining and overriding annotations

- A `@PageFactoryFinder` annotation supplies the HTML/default locator (`ContentType.HTML_OR_DEFAULT`), so it can be combined on the same field or widget class with mobile native annotations such as `@UiAutomator2FindBy` or `@XCUITestFindBy`.
- Combining multiple HTML/default finder annotations (`@FindBy`, `@FindBys`, `@FindAll`, or any `@PageFactoryFinder` annotation) on the same field throws `IllegalArgumentException`. On a `Widget` class, declaring multiple default finder annotations resolves deterministically in priority order (`@FindBy` > `@FindBys` > `@FindAll` > custom `@PageFactoryFinder` annotations sorted by annotation class name), continuing to the next finder if a builder returns `null`.
- On `Widget` classes, finders declared directly on a subclass override superclass finders (including `@Inherited` custom annotations) instead of conflicting with them. Inherited custom finders from a base widget are used when the subclass declares no finder annotation of its own.

