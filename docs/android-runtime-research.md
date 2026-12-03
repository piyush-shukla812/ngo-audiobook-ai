# Android runtime research

Research checked on 3 December 2026.

## Candidate: sherpa-onnx

Official repository: https://github.com/k2-fsa/sherpa-onnx

The upstream project documents:
- Local text-to-speech (TTS), not only speech recognition.
- Android support, including 64-bit ARM.
- Java and Kotlin APIs.
- An Android standalone TTS demo and a separate Android TTS-engine demo.

This makes it a strong candidate for the Android-native app. We should use the official Android TTS sample as the implementation reference rather than inventing native bindings.

## Candidate: Piper voices

Engine: https://github.com/OHF-Voice/piper1-gpl

The Piper voice catalogue lists Hindi (India, hi_IN) and English variants. However, language availability is not the same as a verified distribution license. Each exact model needs its own model-card and training-chain review.

Piper engine licensing guidance:
https://github.com/OHF-Voice/piper1-gpl/blob/main/docs/LICENSING.md

## Decisions still required before packaging

1. Select a Hindi voice model whose quality is acceptable and whose license chain permits the NGO's intended use.
2. Select an English voice model on the same basis.
3. Confirm whether models are downloaded separately by the user or bundled in an APK. Separate downloads are preferable for APK size and licensing clarity.
4. Confirm the exact sherpa-onnx Android library version and API by matching the current upstream sample.
5. Implement M4A/AAC export first. MP3 requires an additional encoder and its own license review.

## Important limitation

This research establishes a viable technical direction, not a completed app or a guarantee that every model is free for public redistribution. The app must display the model's terms before a user downloads or publishes audio from it.
