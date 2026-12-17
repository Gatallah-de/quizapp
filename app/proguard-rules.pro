# Project-specific R8/ProGuard rules for release builds.
#
# Referenced from app/build.gradle.kts. Minification is currently disabled
# (isMinifyEnabled = false), so these rules are not applied yet. Room,
# Compose and Navigation ship their own consumer rules, so no extra keep
# rules are needed for them when minification is turned on.
