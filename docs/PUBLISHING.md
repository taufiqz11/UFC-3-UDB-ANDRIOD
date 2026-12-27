# Publish to GitHub

## Repository information

**Suggested repository name:** ultimate-dream-battle-android-launcher

**Description:** Unofficial Android launcher and customizable touchscreen controls for Dream Battle 1.4.3, preserving the original native engine. Source and local-build tools.

**Topics:** android, launcher, touchscreen-controls, sdl3, gamepad, recompilation, vulkan, java, cpp, python

**Visibility:** Public, after you have reviewed the contents and attribution. Never publish a private base APK, game assets, keys or logs.

## Create the repository

1. Extract this ZIP. Open the folder containing README.md, LICENSE, src and build.py.
2. In GitHub, create a new empty repository using the suggested name. Do not initialize it with a second README, license or .gitignore, since this package already has them.
3. Copy the HTTPS repository URL from GitHub.
4. In PowerShell opened in the extracted root, run the following (replace the placeholder with your actual GitHub username or account URL):

```powershell
git init
git add .
git status --short
git commit -m "Release V5.1.4 final Android launcher source"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/ultimate-dream-battle-android-launcher.git
git push -u origin main
```

Review git status before committing. There should be source files, generated launcher art, tests, and docs only. If Git asks for your identity, configure your own Git author name and verified email. Do not set ChatGPT as a fake human account.

## Release

If updating an existing V5 repository, copy this source tree over the previous source, retaining its Git history. Review the diff and never add base APKs or signing keys.

In the repository's Releases section, draft a release with tag `v5.1.4-final`, title **Ultimate Dream Battle Android Launcher — V5.1.4 Final (Source)**, and paste [RELEASE_NOTES.md](../RELEASE_NOTES.md). Mark as a pre-release until a signed APK has been locally built and device-tested. GitHub provides source ZIP/TAR archives automatically. If you attach a supplementary file, attach the source-only build kit, not the base or generated APK.

ChatGPT (OpenAI) is already credited as an AI-assisted contributor in CONTRIBUTORS.md, CREDITS, README and the source for the in-app Credits screen. GitHub's automated Contributors graph counts actual commits and cannot list an invented AI GitHub account. The explicit docs are the accurate attribution.

All native original-project credit and license notices are retained. Review the public display name and wording before publication. You own the release account and control the decision to publish.

The repository includes .github/FUNDING.yml for the optional Buy Me a Coffee Sponsor button. Keep the Discord server invite in README, and ensure the invite remains valid.

Never commit a private launcher-icon image or a build containing third-party artwork unless you have redistribution rights. Use the clean public build kit.
