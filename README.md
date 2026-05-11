# ReferralSDK — Android SDK

Official Android SDK for [ReferralSDK](https://referralsdk.com) — add a referral programme to your Android app in minutes.

## Requirements

- Android API 21+
- Kotlin 1.9+

## Installation

### Step 1 — Add JitPack to your repositories

In `settings.gradle.kts`:
```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

### Step 2 — Add the dependency

In your app's `build.gradle.kts`:
```kotlin
dependencies {
    implementation("com.github.AlexPestre:referralsdk-android:1.0.0")
}
```

## Quick Start

```kotlin
// Application.onCreate() or MainActivity.onCreate()
ReferralSDK.configure(
    context = this,
    configuration = ReferralSDK.Configuration(
        apiKeyPublic = "YOUR_PUBLIC_KEY",
        hmacSecret   = "YOUR_HMAC_SECRET"
    )
)

// Generate a referral code for the current user
val code = ReferralSDK.shared.generateReferralCode(
    referrerId = currentUserId,
    programId  = "YOUR_PROGRAM_ID"
)

// Redeem a referral code (new user onboarding)
val result = ReferralSDK.shared.redeemReferralCode(
    code      = "ALEX25",
    refereeId = newUserId
)
if (result.valid) {
    // Referral recorded successfully
}

// Create a direct referral (without code)
val referral = ReferralSDK.shared.createReferral(
    referrerId = referrerUserId,
    refereeId  = newUserId,
    programId  = "YOUR_PROGRAM_ID"
)
```

All methods are `suspend` functions — call them from a coroutine scope:
```kotlin
lifecycleScope.launch {
    try {
        val code = ReferralSDK.shared.generateReferralCode(...)
    } catch (e: ReferralSDKException) {
        // handle error
    }
}
```

## Documentation

Full documentation and integration guides are available in your [ReferralSDK dashboard](https://referralsdk.com/apps).

## License

Proprietary — © Alexandre Pestre Conseil et Édition
