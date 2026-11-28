# Contributing to the Coilix Framework plugin

Thank you for helping. This repository holds the IntelliJ IDEA plugin for the [Coilix](https://github.com/Coilix/coilix) framework. Build and run instructions (in Polish) are in [README.md](README.md), and design decisions are in [docs/adr/](docs/adr/).

## Before you start

- For anything larger than a small fix, open an issue first so we can agree on the approach.
- A change that needs the framework to behave differently (for example a new synthetic member) starts in the [Coilix](https://github.com/Coilix/coilix) repository, so that the compiler plugin and the IDE stay in sync.

## Workflow

1. Branch from `master`: `feature/short-description` or `fix/short-description`.
2. Keep each pull request to one feature or one fix. Commit messages are in English and describe what the change adds or fixes.
3. Sign off every commit (see [Developer Certificate of Origin](#developer-certificate-of-origin)): `git commit -s`.
   Commit messages, pull requests, comments and issues must not say that the change was made with AI tools or agents: no `Co-Authored-By` trailers for AI tools, no "Generated with …" lines and no mentions of a model or assistant.
4. Before opening a pull request, run:

   ```sh
   ./gradlew test verifyPluginStructure verifyPlugin buildPlugin
   ```

   A bug fix starts with a regression test (`BasePlatformTestCase` or a plain unit test).
5. Rebase on `master` and open a pull request against `master`. Pull requests are merged with "Squash and merge", so the pull request title becomes the commit title on `master`.

## Code rules in short

- Kotlin, one feature per package `dev.coilix.intellij.<feature>`.
- The IDE must agree with the Coilix compiler plugin: the same annotation detection and the same member types.
- Every new class has tests.
- No code copied from other plugins unless its license is compatible with Apache-2.0 and the source is credited.

## Developer Certificate of Origin

The project uses the [Developer Certificate of Origin 1.1](https://developercertificate.org/) instead of a contributor license agreement. By adding a `Signed-off-by` line to a commit, you certify that you wrote the change or otherwise have the right to submit it under the Apache License 2.0:

```text
Signed-off-by: Your Name <your.email@example.com>
```

`git commit -s` adds the line using your `user.name` and `user.email`.

## License

By contributing, you agree that your contributions are licensed under the [Apache License, Version 2.0](LICENSE).
