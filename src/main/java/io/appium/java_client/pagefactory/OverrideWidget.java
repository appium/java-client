/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * See the NOTICE file distributed with this work for additional
 * information regarding copyright ownership.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.appium.java_client.pagefactory;

import io.appium.java_client.support.pagefactory.internal.SkipDefaultDecorator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * This annotation should mark an abstract/certain Widget object class
 * or field that declares some abstract/certain Widget object class or a public interface
 * implemented by those classes. A package-private or protected interface is rejected with
 * {@link IllegalArgumentException}. A public interface is accepted when this library's
 * class loader can see it, or when its class loader can see this library. Otherwise
 * initialization throws {@link IllegalArgumentException}.
 * io.appium.java_client.pagefactory.Widget is the Appium-specific extension of the
 * Page Object design pattern.
 * About the Page Object design pattern please read these documents:
 * - https://code.google.com/p/selenium/wiki/PageObjects
 * - https://code.google.com/p/selenium/wiki/PageFactory
 */
@SkipDefaultDecorator
@Retention(RetentionPolicy.RUNTIME) @Target({ElementType.FIELD}) public @interface OverrideWidget {
    /**
     * This property is designed for HTML (browser or web view) content.
     * A declared class should not be abstract. It must be a subclass of the field type,
     * or an implementation of the field type when that type is an interface.
     *
     * @return a class which extends {@link io.appium.java_client.pagefactory.Widget}
     */
    Class<? extends Widget> html() default Widget.class;

    /**
     * This property is designed for Android native content.
     * A declared class should not be abstract. It must be a subclass of the field type,
     * or an implementation of the field type when that type is an interface.
     *
     * @return a class which extends {@link io.appium.java_client.pagefactory.Widget}
     */
    Class<? extends Widget> androidUIAutomator() default Widget.class;

    /**
     * This property is designed for iOS native content when
     * {@link io.appium.java_client.remote.AutomationName#IOS_XCUI_TEST} automation is used.
     * A declared class should not be abstract. It must be a subclass of the field type,
     * or an implementation of the field type when that type is an interface.
     *
     * @return a class which extends {@link io.appium.java_client.pagefactory.Widget}
     */
    Class<? extends Widget> iOSXCUITAutomation() default Widget.class;

    /**
     * This property is designed for Windows native content.
     * A declared class should not be abstract. It must be a subclass of the field type,
     * or an implementation of the field type when that type is an interface.
     *
     * @return a class which extends {@link io.appium.java_client.pagefactory.Widget}
     */
    Class<? extends Widget> windowsAutomation() default Widget.class;
}
