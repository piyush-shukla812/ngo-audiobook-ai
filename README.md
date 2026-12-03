# NGO Audiobook AI

A free-first, Android-first audiobook creator for NGO-approved books and learning material.

**Goal:** turn permitted Hindi and English text into natural-sounding downloadable audio, with chapter-wise generation and export to M4A/MP3.

## Project principles
- Android phone is the primary device; no computer is required for the intended user workflow.
- Offline/local speech generation is the target. No paid speech API, subscription, or per-minute service is part of the core design.
- Hindi and English are first-class languages.
- Work chapter by chapter so long books do not fail as one huge conversion.
- Keep source text, generated audio, and voice/model information organized.
- Never assume that an open-source engine automatically makes every voice model or book free to redistribute.

## Current status
The repository now contains an initial Android prototype and an automated GitHub Actions APK build. The first prototype uses the Android system Text-to-Speech engine and saves WAV files. It only selects voices marked as not requiring a network connection. This is a practical phone-first test harness, not yet the final high-quality offline engine.

## Proposed technology
- **Android app:** Kotlin + Jetpack Compose.
- **Prototype speech runtime:** Android system TextToSpeech, restricted to installed voices marked offline. This avoids paid APIs and proves the end-to-end phone workflow.
- **Planned speech runtime:** sherpa-onnx Android runtime, with compatible local TTS models, after exact Hindi/English models and licenses are validated.
- **Initial model investigation:** Piper-compatible Hindi and English voices, plus other sherpa-onnx-supported models if they provide better quality and licensing.
- **Prototype audio export:** WAV.
- **Planned audio export:** M4A/AAC, then MP3 after adding and testing an encoder.
- **Storage:** Android app-private storage and user-selected export folder.

No model is bundled until its model card, dataset lineage, attribution, and redistribution terms have been checked.

## Planned workflow
1. Import or paste NGO-approved text.
2. Split the book into chapters and manageable paragraphs.
3. Select Hindi or English and an installed voice.
4. Preview a short passage.
5. Generate chapter audio offline.
6. Listen, regenerate a paragraph if needed, and join chapters.
7. Export M4A; add MP3 export in a later milestone.
8. Keep a project manifest with source title, chapter order, voice/model, and license notes.

## Important permissions
Only use books and recordings that the NGO has permission to convert and distribute. Before publishing generated audio, verify both the book's copyright/permission and the specific TTS voice/model's license and attribution requirements.

## Development milestones
- [x] Create project repository and define free-first scope.
- [ ] Verify Android-compatible Hindi and English model options and their licenses.
- [x] Build initial Android app shell and local speech generation flow.
- [ ] Add persistent audiobook project and chapter storage.
- [ ] Add text import/paste and chapter splitting.
- [ ] Integrate offline TTS and voice preview.
- [ ] Add chapter playback and M4A export.
- [ ] Add MP3 export, long-book reliability, and accessibility testing.
- [ ] Produce a signed APK and simple phone installation guide.

## References
- [Piper TTS engine](https://github.com/OHF-Voice/piper1-gpl)
- [Piper voice catalogue](https://github.com/rhasspy/piper/blob/master/VOICES.md)
- [Piper voice licensing guidance](https://github.com/OHF-Voice/piper1-gpl/blob/main/docs/LICENSING.md)
- [sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx)

## License
Project source licensing will be selected before public release. Third-party engines, models, datasets, and books retain their own licenses and permissions.


## Build the APK

Every push to `main` triggers the GitHub Actions workflow **Build Android APK**. The debug APK is uploaded as an artifact named `ngo-audiobook-ai-debug` and is retained for 14 days. Open the repository's **Actions** tab, select the latest successful run, and download the artifact.

The prototype currently exports WAV, not MP3/M4A. Do not treat this first build as the final audiobook publishing release.
