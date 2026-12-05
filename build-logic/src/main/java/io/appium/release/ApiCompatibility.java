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

package io.appium.release;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Decides whether the API changes of a unit since its last release are announced: a change that breaks the callers
 * is allowed in a major version (a breaking commit) or in a prerelease line, never silently.
 */
final class ApiCompatibility {
    private ApiCompatibility() {
    }

    /** The classes of a japicmp XML report with a change that breaks the binary or the source compatibility. */
    static List<String> incompatibleClasses(File report) throws IOException {
        List<String> result = new ArrayList<>();
        try {
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(report);
            NodeList classes = doc.getElementsByTagName("class");
            for (int i = 0; i < classes.getLength(); i++) {
                Element element = (Element) classes.item(i);
                if ("false".equals(element.getAttribute("binaryCompatible"))
                        || "false".equals(element.getAttribute("sourceCompatible"))) {
                    result.add(element.getAttribute("fullyQualifiedName"));
                }
            }
        } catch (ParserConfigurationException | SAXException e) {
            throw new IOException("Cannot read " + report + ": " + e.getMessage(), e);
        }
        return result;
    }

    /**
     * @param lastVersion the version of the last release of the unit
     * @param pending the commits of the unit since that release
     * @return why the breaking changes are not announced, empty when they are (or the release is a prerelease)
     */
    static Optional<String> undeclared(Version lastVersion, List<ConventionalCommit> pending) {
        if (lastVersion.isPrerelease()) {
            return Optional.empty(); // a prerelease line may break between its releases
        }
        Optional<Version.Bump> bump = BumpCalculator.calculate(pending);
        if (bump.isPresent() && bump.get() == Version.Bump.MAJOR) {
            return Optional.empty();
        }
        return Optional.of("no breaking commit (any type with !, e.g. feat!:, or a BREAKING CHANGE footer) since " + lastVersion
                + ", but the next release is " + bump.map(b -> lastVersion.bump(b).toString()).orElse("not planned"));
    }
}
