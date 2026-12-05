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

package io.appium.java_client.internal.pagefactory.interceptors;

import io.appium.java_client.proxy.MethodCallListener;
import io.appium.java_client.support.pagefactory.ElementLocator;
import org.jspecify.annotations.Nullable;
import org.openqa.selenium.WebElement;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

/** Base class of interceptors of method calls on a list of elements. */
public abstract class InterceptorOfAListOfElements implements MethodCallListener {
    /** The locator used to find the elements. */
    public final ElementLocator locator;

    /**
     * Creates a new interceptor.
     *
     * @param locator the locator of the elements
     */
    public InterceptorOfAListOfElements(@Nullable ElementLocator locator) {
        this.locator = locator;
    }

    /**
     * Handles the intercepted method call.
     *
     * @param elements the found elements
     * @param method the intercepted method
     * @param args the method arguments
     * @return the call result
     * @throws Throwable if the call fails
     */
    public abstract Object getObject(
            List<WebElement> elements, Method method, Object[] args
    ) throws Throwable;

    @Override
    public Object call(Object obj, Method method, Object[] args, Callable<?> original) throws Throwable {
        if (locator == null || Object.class == method.getDeclaringClass()) {
            return original.call();
        }

        final var realElements = new ArrayList<>(locator.findElements());
        return getObject(realElements, method, args);
    }
}
