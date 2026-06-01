package com.example.data

data class PromptTemplate(
    val id: String,
    val title: String,
    val category: String,
    val promptContent: String,
    val notes: String = "",
    val tags: List<String> = emptyList(),
    val aiTool: String = "Generic"
) {
    val tagsString: String
        get() = tags.joinToString(",")
}

object PromptTemplates {
    val list = listOf(
        PromptTemplate(
            id = "tmpl_1",
            title = "Explain Like I'm Five (ELI5)",
            category = "Study",
            promptContent = "Explain [complex topic] in extremely simple terms, as if I am 5 years old. Use analogies, everyday comparisons, and clear language. Avoid any technical jargon unless you immediately explain it with a basic illustration.",
            notes = "Perfect for breaking down advanced theories, science concepts, or business terminology.",
            tags = listOf("ELI5", "Study", "Explain"),
            aiTool = "ChatGPT"
        ),
        PromptTemplate(
            id = "tmpl_2",
            title = "Feynman Study Technique Coach",
            category = "Study",
            promptContent = "I want to understand [subject]. Act as a Socratic tutor. Ask me to explain the concept to you in my own words. After I respond, point out any gaps in my understanding, simplify the definitions, and ask follow-up questions to help me build solid knowledge.",
            notes = "The ultimate study companion for deep visual or verbal thinkers and students.",
            tags = listOf("Socratic", "Memory", "Feynman"),
            aiTool = "Claude"
        ),
        PromptTemplate(
            id = "tmpl_3",
            title = "YouTube Video Script Builder",
            category = "Content Writing",
            promptContent = "Act as an expert YouTube scriptwriter. Write a full engaging script about [topic]. The script must include:\n1. A high-retention HOOK (first 10 seconds)\n2. An INTRO outlining the value\n3. Key BODY points (1, 2, 3) with dynamic visual triggers/B-roll cues\n4. A call to action (CTA)\n5. An OUTRO leading to another video.\nTone: Energetic, conversational, and direct.",
            notes = "Highly optimized for retention metrics and active viewer engagement.",
            tags = listOf("YouTube", "Script", "Video"),
            aiTool = "Gemini"
        ),
        PromptTemplate(
            id = "tmpl_4",
            title = "Blog Post Intro & Hook Generator",
            category = "Content Writing",
            promptContent = "Write 5 alternative highly engaging introductory paragraphs for a blog post about [target topic]. Each alternative must use a different style: 1) A shocking statistic, 2) A direct narrative/story, 3) A thought-provoking question, 4) A contrarian viewpoint, 5) A pain-point empathy statement.",
            notes = "Cure writer's block by getting varied templates for your article hook.",
            tags = listOf("Blog", "SEO", "Copywriting"),
            aiTool = "ChatGPT"
        ),
        PromptTemplate(
            id = "tmpl_5",
            title = "Deep-Dive Debugger & Explainer",
            category = "Coding",
            promptContent = "Analyze the following block of code and identify potential bugs, memory leaks, performance bottlenecks, or logical flaws. For each issue found:\n1. Explain WHY it is an issue.\n2. Show the problematic lines.\n3. Provide a corrected, clean-architecture, optimized refactoring of the code.\n\nCode to analyze:\n[Insert Code Here]",
            notes = "Saves hours of debugging by analyzing edge cases and standard Kotlin/React patterns.",
            tags = listOf("Debug", "Refactoring", "Clean Code"),
            aiTool = "Claude"
        ),
        PromptTemplate(
            id = "tmpl_6",
            title = "Unit Test Generator Suite",
            category = "Coding",
            promptContent = "Generate a comprehensive suite of unit tests for this function. Include standard happy paths, extreme boundary conditions, null inputs, error states, and invalid arguments. Use [testing framework name] syntax and follow modern best testing practices.\n\nFunction:\n[Insert Code Here]",
            notes = "Speed up test coverage significantly across any frontend or backend language.",
            tags = listOf("Testing", "JUnit", "TDD"),
            aiTool = "ChatGPT"
        ),
        PromptTemplate(
            id = "tmpl_7",
            title = "Viral Instagram Hook Specialist",
            category = "Marketing",
            promptContent = "Generate 10 scroll-stopping text hook options for an Instagram Reel or TikTok about [topic] aimed at [target audience]. Ensure each hook creates curiosity, addresses a specific desire, or triggers FOMO. Include brief suggestions for the visual layout of each hook.",
            notes = "Excellent for increasing the initial 3-second view rate on social platforms.",
            tags = listOf("Social Media", "Reels", "TikTok"),
            aiTool = "Gemini"
        ),
        PromptTemplate(
            id = "tmpl_8",
            title = "Cold Client Pitch Email",
            category = "Email",
            promptContent = "Write a highly personalized cold pitch email to [target contact/role] at [company name]. State our unique value proposition in offering [service/product] to solve [specific client pain-point]. Keep the tone professional, concise, respectful, and include a clear, zero-friction call to action (e.g., a simple 5-minute feedback chat). Maximum 150 words.",
            notes = "Proven high-conversion layout for freelancers and outbound B2B teams.",
            tags = listOf("Sales", "Email", "Freelance"),
            aiTool = "ChatGPT"
        ),
        PromptTemplate(
            id = "tmpl_9",
            title = "Productivity System customizer",
            category = "Productivity",
            promptContent = "Act as an elite executive productivity consultant. Design a weekly routine system for [profile/role] who is struggling with [specific challenge, e.g., context switching or email fatigue]. The system should balance deep work blocks, administrative sessions, breaks, and utilize the [time-blocking method, e.g., Time Boxing or Pomodoro].",
            notes = "Get an adjustable calendar and focus habit schedule built for you.",
            tags = listOf("Routine", "Focus", "TimeBox"),
            aiTool = "Claude"
        ),
        PromptTemplate(
            id = "tmpl_10",
            title = "AI Art Prompt Builder (Midjourney)",
            category = "Design",
            promptContent = "Convert the descriptive idea '[raw design concept]' into an optimized, photorealistic, professional level prompt for Midjourney v6. Include precise details about composition, lighting style (e.g., cinematic, volumetric haze), camera type and lens details, color grading, and aspect ratio parameters (`--ar 16:9` or `--ar 4:5`). Do not use vague fluff words.",
            notes = "Translates simple ideas into professional photographic and render prompt syntaxes.",
            tags = listOf("Midjourney", "Art", "UI"),
            aiTool = "Midjourney"
        ),
        PromptTemplate(
            id = "tmpl_11",
            title = "Interview Prep Mock Panel",
            category = "Personal",
            promptContent = "Act as an expert interviewer for the position of [role] at [company]. Ask me 5 interview queries, one by one (waiting for my response after each), spanning core technical scenarios, visual design thinking, and typical behavioral alignment situations. Provide brief actionable feedback after my response of each.",
            notes = "The finest interactive tool for preparing for major corporate or engineering interviews.",
            tags = listOf("Interview", "Career", "CareerPrep"),
            aiTool = "Claude"
        )
    )
}
