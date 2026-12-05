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

package io.appium.java_client.drivers.xcuitest;

import io.appium.java_client.contexts.NoSuchContextException;
import io.appium.java_client.testkit.TestUtils;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import static io.appium.java_client.contexts.HasBrowserCheck.NATIVE_CONTEXT;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.StringContains.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class XCUITestContextTest extends BaseXCUITestWebViewTest {

    @Test public void testGetContext() {
        assertEquals(NATIVE_CONTEXT, driver.getContext());
    }

    @Test public void testGetContextHandles() {
        // this test is not stable in the CI env due to simulator slowness
        Assumptions.assumeFalse(TestUtils.isCiEnv());

        assertEquals(2, driver.getContextHandles().size());
    }

    @Test public void testSwitchContext() throws InterruptedException {
        // this test is not stable in the CI env due to simulator slowness
        Assumptions.assumeFalse(TestUtils.isCiEnv());

        driver.getContextHandles();
        findAndSwitchToWebView();
        assertThat(driver.getContext(), containsString("WEBVIEW"));
        driver.context(NATIVE_CONTEXT);
    }

    @Test public void testContextError() {
        // this test is not stable in the CI env due to simulator slowness
        Assumptions.assumeFalse(TestUtils.isCiEnv());

        assertThrows(NoSuchContextException.class, () -> driver.context("Planet of the Ape-ium"));
    }
}
