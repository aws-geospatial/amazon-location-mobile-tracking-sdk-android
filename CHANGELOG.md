# 2.0.0

### ⚠ Breaking changes

- Apps now need Kotlin 2.3 or later. The SDK is built with Kotlin 2.4.21, and so is the AWS SDK for Kotlin version it depends on.
- The minimum supported Android version is now Android 7.0 (API level 24), the AWS SDK for Kotlin's minimum. It was API level 21.
- Updated `software.amazon.location:auth` from `1.1.3` to `2.0.0`, which has the same requirements.
- Updated the AWS SDK for Kotlin `location` dependency from `1.3.112` to `1.9.61`. Apps that use the AWS SDK for Kotlin should move to `1.9.61` or later.

### ✨ Features and improvements

- Updated Room from `2.6.1` to `2.8.5`. The database schema is unchanged.

# 1.0.2

### ✨ Features and improvements

- Updated `software.amazon.location:auth` dependency from `1.1.0` to `1.1.3`
- Updated the AWS SDK for Kotlin `location` dependency from `1.3.65` to `1.3.112`

# 1.0.1

### ✨ Features and improvements

- Several Dependency updates.

# 1.0.0

### ✨ Features and improvements

- Supports the latest version of Auth SDK, which has an improved API.

# 0.2.5

### ✨ Features and improvements

- Added support for devices without Google Play Services

# 0.2.4

### ✨ Features and improvements

- Refactor Tracking SDK to use AWS SDK for Kotlin instead of AWS SDK for Android
- Add GitHub build and publish actions

# 0.0.2

### ✨ Features and improvements

- Create utilities to track a device's positions and send the positions to Amazon Location Service.

# 0.0.1

### ✨ Features and improvements

- Create utilities to track a device's positions and send the positions to Amazon Location Service.
