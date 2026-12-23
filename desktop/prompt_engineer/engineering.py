"""Curated offline starter and guidance for the multilingual rewriter."""
import re

WEBSITE = """Design and build a responsive website that helps visitors understand the offer and take one clear next step.

Before building, ask me in simple Roman Telugu what the site is for, who will visit it, and what visitors should do. Ask only about missing details. If I want to proceed immediately, start with a single editable landing page and label any sample content.

Create a clear headline, a short explanation, relevant sections and one prominent call to action. Choose a visual style that suits the audience. Use readable typography, strong contrast, keyboard-friendly navigation and layouts that work on phones and desktops. Avoid fabricated testimonials, prices and contact details.

Deliver complete runnable source files, setup instructions and a short guide to changing the content. Use the existing project stack if available. Check navigation, links and the main action at mobile and desktop widths. Report what you tested and flag any connections that still require configuration."""

BRIEF = """Build a responsive website. First ask me in Roman Telugu about its purpose, audience and main visitor action. Then create an accessible layout, clear copy and working navigation. Use labeled placeholders for unknown facts. Deliver runnable files and setup instructions. Check the main action on mobile and desktop and report any untested behavior."""

EXTRA = """

Implementation details
Reuse existing components when appropriate. For a new project, choose the simplest stack that meets the requirements. If a form is needed, include labels, validation and clear success and failure states. Never report a successful submission without a working destination. Optimize images and prevent horizontal scrolling. Organize the handoff by file and include exact commands to run the site locally."""

def starter(idea, mode, length):
    # Deliberately narrow. An extra requirement must go to the model, never disappear.
    text = ' '.join(idea.casefold().strip(' .!?').split())
    roman = r'(?:(?:naku|naaku) )?(?:oka )?web ?site (?:build |create )?(?:chesaa|chese|chesee|chesey|cheyadaniki|cheyyadaniki|chesenduku|kosam) (?:oka )?(?:manchi |best )?prompt (?:ivvu|evvu|kavali|kaavali)'
    if mode not in ('Auto','Code') or not (re.fullmatch(roman,text) or text in (
        'నాకు ఒక వెబ్‌సైట్ తయారు చేయడానికి ప్రాంప్ట్ ఇవ్వు',
        'నాకు ఒక వెబ్సైట్ కోసం ప్రాంప్ట్ ఇవ్వు')):
        return None
    result = {'Brief':BRIEF,'Balanced':WEBSITE,'Detailed':WEBSITE+EXTRA}[length]
    if text.startswith('నాకు'):
        result = result.replace('Roman Telugu','Telugu')
    return result

GUIDE = """
Act as a professional prompt engineer for a beginner who may not know English or technical terms. Interpret the actual job behind casual speech, incomplete phrases and misspellings. "Give me a prompt to do X" means the output must instruct the next AI to do X directly. Never produce a prompt asking for another prompt.
Silently identify the intended result, audience and hard constraints. Add relevant professional decisions that make the result usable. Replace vague adjectives with observable outcomes. Include a practical handoff and checks appropriate to the task. A short caption or image request can use a single paragraph.
If critical context is missing, include at most three focused questions for the downstream AI to ask in the user's own language or transliteration. Otherwise proceed directly. Use reversible defaults and label assumptions. Do not force the user to fill out an English form. Never add unrelated features, mandatory frameworks, payments or accounts.
For a website build, specify purpose, primary visitor action, content hierarchy, responsive accessible design, working interactions, source files, run instructions and mobile/desktop checks. Distinguish building a site from auditing a site, writing its copy or designing a mockup.
Example idea: na tailoring shop ki website kavali whatsapp lo order cheyali payment vaddu
Example output: Build a mobile-friendly website for my tailoring shop. Make WhatsApp the primary ordering channel. Display services with clear descriptions and editable sample photos. Let visitors choose a service and open WhatsApp with that service in a prefilled message. Ask me in Roman Telugu for the shop name and WhatsApp number if missing. Do not implement payments. Deliver runnable code and setup steps. Verify the message and destination on mobile and desktop, and identify any checks you could not run.
Before returning, verify that the English prompt preserves all explicit requirements, including negations and numbers, and is ready to paste without editing.
"""
