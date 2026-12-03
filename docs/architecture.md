# Architecture

## Product target
A native Android application that can create audiobooks locally, without sending book text to a paid cloud service.

## App layers
1. **Library:** create audiobook projects; store title, language, source notes, permission notes, chapter order, and generation status.
2. **Text intake:** paste text in the first prototype; add TXT import next; add PDF/EPUB extraction only after the basic flow is stable. Preserve paragraph boundaries and allow manual chapter splitting.
3. **Text preparation:** split long chapters into safe chunks; keep punctuation and paragraph boundaries; provide preview and correction before synthesis. Do not silently translate or rewrite source material.
4. **Speech engine adapter:** hide model/runtime details behind a common interface; load models stored on device; run synthesis locally; support Hindi and English model profiles; show model size, license, and attribution before installation.
5. **Audio pipeline:** synthesize each chunk; save temporary chunk audio; join chunks in order with short pauses; keep chapter-level files so failed chapters can be retried; export M4A/AAC first and add MP3 after selecting a maintained encoder.
6. **Playback and export:** play, pause, seek, and resume; export to a user-selected Android folder; use clear filenames and a chapter manifest.

## Proposed interfaces
- TtsEngine: list voices, load voice, synthesize text, release resources.
- AudioExporter: combine chunks and export a selected format.
- BookRepository: save projects, chapters, and generation state.
- TextImporter: convert supported input files into editable text.

## Reliability requirements
- Never hold an entire book in memory.
- Generate one chunk at a time.
- Persist progress after every chunk.
- Allow pause/cancel and retry.
- Keep temporary files until final export succeeds.
- Show storage requirements before large jobs.
- Handle Android background execution limits explicitly.

## Privacy
Book text and generated audio should remain on the phone by default. Any optional online model download must be clearly separated from synthesis. No analytics or upload of book content is required for the core app.

## First playable milestone
A single screen flow: paste a short paragraph, select a locally installed test voice, generate speech, play it, and save the result as an audio file. This is a technical proof, not yet a full audiobook publisher.
