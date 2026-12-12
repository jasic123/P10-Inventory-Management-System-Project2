# Project 2 Video Add-on Recording Script

## Current draft status

`docs/video/gui-demonstration-with-voice.mp4` is a 2:19 draft at 1600x1168 with an AAC narration track.

It covers:

- System functionality: add product, validation feedback, stock operations, movement history.
- The form-retention UI fix after a validation error.
- A short code-structure slide at the end.

It does not yet cover:

- How GenAI was used across the project.
- One AI-generated defect with its fixing commit and passing JUnit test.
- Confirmed speaking time from both team members.

The existing narration captions all use a single first-person voice, so the final video must explicitly include both Jiajun Wang and Angzhan Wu.

## What must be added

### Segment A: GenAI usage

- Speaker: Jiajun Wang
- Target length: 60-90 seconds
- Slide: `docs/video/slides/genai-usage.png`

Narration to read (adjust wording naturally while speaking):

> Project 2 used three combinations of generative AI tools. Claude Code with DeepSeek-v4.1-flash produced the first Swing GUI draft. Codex with DeepSeek-v4.1-flash supported the Derby database and DAO layer, the inventory business rules, the JUnit tests, and the architecture and test documentation. Codex with Muse Ember 1.1 was used for debugging and defect fixes. We did not accept generated code without checking it. Every change was built with Maven and verified with the JUnit suite. We also rejected design patterns that would add complexity without solving a real problem, such as a global Singleton or an unnecessary Factory. The full suite currently runs 22 tests with no failures.

### Segment B: Defect found and fixed

- Speaker: Angzhan Wu
- Target length: 90-120 seconds
- Slide: `docs/video/slides/defect-fix.png`
- Show the actual commit and test after the narration.

Narration to read (adjust wording naturally while speaking):

> During review we found a real defect in the AI-assisted implementation. The movement note was validated using its trimmed length, but the original untrimmed value was stored. A note with 500 valid characters plus trailing spaces could pass validation and then fail inside Derby because the stored value exceeded the column limit. We fixed it in commit deae481 by adding normalizeNote, which trims the note before both validation and persistence. We added the regression test InventoryServiceTest.noteAtLengthLimitWithTrailingSpacesIsTrimmedAndAccepted. Running that test now gives one test, zero failures, and zero errors.

Run this on screen:

```text
mvn -Dtest=InventoryServiceTest#noteAtLengthLimitWithTrailingSpacesIsTrimmedAndAccepted test
```

### Segment C: Introduction and closing with both members

- Speakers: Jiajun Wang and Angzhan Wu
- Target length: 20-30 seconds

Suggested exchange:

> Jiajun: This is group P10. Project 2 extends our Project 1 Inventory Management System with a Java Swing GUI, embedded Apache Derby, DAO interfaces, and a larger JUnit test suite.
>
> Angzhan: The final build runs 22 tests with no failures, and the application starts without a separate database server.
>
> Jiajun: The report, source code, and demonstration video are included in the submission package.
>
> Angzhan: Thank you for watching.

## Editing options

Option 1, preferred if the current demo is kept:

1. Record Segment C as a short introduction.
2. Record Segment A and Segment B.
3. Insert C at the start, and A and B before the existing code-structure slide.
4. Keep the existing GUI demonstration in the middle.

Option 2, preferred if a clean single recording is easier:

1. Follow `docs/demonstration-video-plan.md`.
2. Record the full 7-9 minute flow in one pass.
3. Use the current draft only as a reference for the GUI demonstration.

## Final check before upload

- [ ] Total length is under 10 minutes.
- [ ] Jiajun Wang speaks.
- [ ] Angzhan Wu speaks.
- [ ] GenAI usage is explained with concrete tools and tasks.
- [ ] System functionality is demonstrated.
- [ ] Code structure is explained.
- [ ] Commit `deae481` is visible.
- [ ] The regression test is shown passing.
- [ ] No private information is visible on screen.
- [ ] The final video file replaces or supplements the draft in `docs/video/`.
