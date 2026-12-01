package com.hordeslop.wildcards.jinja

import com.hordeslop.wildcards.core.ExtensionContext
import com.hordeslop.wildcards.core.PromptExtension

class JinjaTemplateExtension : PromptExtension {
    override val id: String = "com.hordeslop.wildcards.jinja"

    override suspend fun beforeParse(template: String, context: ExtensionContext): String {
        TODO("Evaluate {% if %}, {% for %}, and {% include %} blocks safely without arbitrary code execution")
    }
}
