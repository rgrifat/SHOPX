# SHOPX Android App

A modern Bengali-marketplace starter app built with Kotlin and Jetpack Compose.

## Included
- Product catalogue with sample products across Fashion, Electronics, Beauty and Home
- Search and category filters
- Product detail dialog
- Add-to-cart and quantity controls
- Cart subtotal
- Checkout form with bKash and Nagad payment-method selection
- Profile placeholder
- SHOPX green-and-white UI

## Open and run
1. Install Android Studio (current stable version).
2. Open this `SHOPX-Android` folder.
3. Let Gradle sync finish.
4. Run the `app` configuration on an Android emulator or a physical device (Android 7.0 / API 24 or newer).

## Important production notes
This is a runnable UI prototype, not a live marketplace backend. Product data and cart state are local sample data and reset when the app process is cleared.

**bKash / Nagad:** selecting a payment method in this prototype does not initiate or collect a real payment. To accept real payments, register a merchant account with the provider, obtain official API credentials, and integrate the provider's approved checkout flow through a secure backend. Never put merchant secrets in the Android app. Verify payment status server-side before confirming an order.

Before launch, add:
- Backend API and database for products, users, inventory and orders
- Authentication and account recovery
- Server-side order creation and payment verification
- Real delivery fees, shipping zones and order tracking
- Admin dashboard and product management
- Privacy policy, terms, support contacts and security review
- Product images, pricing, stock and tax/shipping rules
- Tests, crash reporting and release signing

## Stack
- Kotlin
- Jetpack Compose
- Material 3
- Android Gradle Plugin 8.7.3
- Kotlin 2.0.21


## Build APK without a computer (GitHub Actions)

This project includes `.github/workflows/android.yml`. Create a GitHub repository, upload the project files (keep the `.github/workflows` folder), then open the repository's **Actions** tab and run **Build SHOPX APK**. When the run finishes, open it and download the `SHOPX-debug-apk` artifact. Extract the downloaded artifact ZIP on your phone and install `app-debug.apk`. GitHub account and internet access are required. The workflow builds a debug APK for testing; a signed release APK is needed for public distribution.
