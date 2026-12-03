# Voice and content permission checklist

A free/open-source TTS engine does not automatically grant rights to every voice model or to the books being narrated.

## For every voice model
Record:
- Exact model name and version.
- Download source.
- Model card URL.
- Dataset license.
- Base/pretrained model and its license lineage.
- Whether attribution is required.
- Whether redistribution of model files is allowed.
- Whether NGO distribution and any fundraising/commercial context are permitted.
- Date the checks were completed.

Do not bundle a voice model in the APK until these checks are complete. Keep its model card with the model when redistribution requires it.

## Piper-specific caution
The Piper engine is GPL-3.0-or-later. Piper's project documentation says it does not grant a blanket license over voice models; each model's rights depend on its training data and trainer. Some voice training chains may include non-commercial or research-only data. Review the exact model card and training chain rather than relying on the language name alone.

Official guidance:
https://github.com/OHF-Voice/piper1-gpl/blob/main/docs/LICENSING.md

## For each book
Record:
- Book title and author.
- Publisher/rights holder.
- NGO permission contact and date.
- Exact permitted uses: conversion, internal listening, public distribution, online sharing, and/or physical distribution.
- Territory and duration limits, if any.
- Required credit wording.

Do not assume that permission to read or possess a book includes permission to create and distribute an audiobook.

## Release gate
A book/voice combination is publishable only after both content permission and voice/model terms have been checked and recorded.
