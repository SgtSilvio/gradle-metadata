# Changelog

## 0.7.0

_2026-03-07_

### 🌟 Features
- Added convenience function for MIT license
  ```kotlin
  metadata {
      license {
          mit()
      }
  }
  ```

### ✨ Improvements
- Lazy loading of classes for integrations, for example `BundleTaskExtension` from the optional bnd plugin
- Use `readableName` instead of project name for bnd `Bundle-Name`

### ℹ️ Miscellaneous
- Increased minimum required Gradle version to 7.0


## 0.6.0

_2024-05-18_

### 🌟 Features
- Integration with the Gradle Plugin Development Plugin

### ✨ Improvements
- Published artifacts are signed

### ℹ️ Miscellaneous
- Increased minimum required Gradle version to 6.6


## 0.5.0

_2023-07-01_

### 🌟 Features
- Use SPDX short/full name and url

### ✨ Improvements
- Fix Gradle 9 deprecation warning
- Move from the old `com.github` to the new `io.github` namespace


## 0.4.0

_2022-11-15_

### 🌟 Features
- Add convention for `github.org` derived from the project `group` without TLDs (org, com, ...)
- Add convention for `github.repo` equal to the project `name`

### ✨ Improvements
- Consistent convention handling, now also for `github.issues` and `github.pages`


## 0.3.0

_2021-06-08_

### 🌟 Features
- Use NamedDomainObjectContainer for developers
- Use InitProvider for nested objects


## 0.2.0

_2021-03-05_

### 🌟 Features
Lazy configuration
- Use `Property` instead of getters and setters
- Configure optional pom/bnd metadata only if it is set


## 0.1.2

_2020-05-17_


## 0.1.1

_2020-05-06_


## 0.1.0

_2020-05-06_
