"""Markdown extension: replaces {{ name }} in the pages with the value of the environment variable DOCS_VAR_<name>.

Gradle sets the variables (gradle/docs.gradle), so that the versions in the install snippets follow the build.
A name without a value fails the build instead of reaching the site.
"""
import os
import re

from markdown import Extension
from markdown.preprocessors import Preprocessor

TOKEN = re.compile(r"\{\{\s*([a-z][a-z0-9_]*)\s*\}\}")


class VersionsPreprocessor(Preprocessor):
    def run(self, lines):
        return [TOKEN.sub(self._value, line) for line in lines]

    @staticmethod
    def _value(match):
        name = match.group(1)
        value = os.environ.get("DOCS_VAR_" + name)
        if value is None:
            raise ValueError("No value for {{ %s }} in the docs: set DOCS_VAR_%s (the docs* Gradle tasks do)" % (name, name))
        return value


class VersionsExtension(Extension):
    def extendMarkdown(self, md):
        # Before the fenced code blocks are stashed, so that the tokens in the samples are replaced too
        md.preprocessors.register(VersionsPreprocessor(md), "docs_versions", 50)


def makeExtension(**kwargs):
    return VersionsExtension(**kwargs)
