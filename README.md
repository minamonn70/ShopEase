# ShopEase Android App

ShopEase is a small Android e-commerce demo written in Java. It uses a local
SQLite database and a native Android interface; it does not connect to an
online store or process real payments.

## Features

- Create an account and sign in using locally stored credentials.
- Add products with a name, whole-number price, stock quantity, and category.
- Browse the product list, search by name, and add available stock to a cart.
- View the cart total, remove an item by tapping it, or clear the cart.
- Keep account, product, and cart data on the device between app launches.

## Open and run in Android Studio

1. Install a recent Android Studio version that supports Android Gradle Plugin
   9.5.3, JDK 27, and Android SDK Platform 37. The project uses Gradle 9.9.4.
2. In Android Studio's Gradle settings, select JDK 27 as the **Gradle JDK**.
   For terminal builds, also set `JAVA_HOME` to that JDK and add
   `%JAVA_HOME%\bin` to `PATH`. The wrapper downloads Gradle 9.9.4 on its
   first run.
3. Open the project root (the folder containing `settings.gradle`) and allow
   Gradle sync to finish. Install Android SDK Platform 37 if prompted.
4. Choose an emulator or connect an Android phone with USB debugging enabled.
5. Select the `app` run configuration and press **Run**.

The Gradle build runs on JDK 27, while Java source and bytecode compatibility
are set to Java 17. Android apps execute on Android Runtime (ART), not a
desktop JDK; keeping the app bytecode at Java 17 avoids depending on Java
language/runtime features unavailable on Android devices.

This project compiles against API 37, targets API 33, and supports Android API
21 and newer. AndroidX AppCompat 1.7.1 is used to retain the API 21 minimum;
the newer AppCompat 1.8 line requires API 23 or newer.

To build an installable debug APK, use **Build > Build APK(s)** in Android
Studio or run `gradlew.bat assembleDebug`. The output is
`app/build/outputs/apk/debug/app-debug.apk`. Copy it to your phone and open it
to install; Android may ask you to allow installs from that file manager.

## Use the app

1. Create an account from the welcome screen; registration opens the shop.
   On later launches, sign in with that username and password.
2. On the shop screen, tap **Add product** to create products for the local
   catalogue.
3. Search by product name or tap a product to add one unit to the cart. Items
   cannot be added beyond their available stock.
4. Tap **My cart** to see the total. Tap a cart row to remove that product, or
   use **Clear cart** to empty the cart.

## Project layout

- `app/src/main/java/com/example/elradwa/e_commerce/` — app screens and SQLite
  database helper.
- `app/src/main/res/layout/` — screen layouts.
- `app/src/main/res/values/` — app name, theme, colors, and spinner choices.
- `app/src/main/AndroidManifest.xml` — application and activity declarations.

The Gradle root project and launcher label are named **ShopEase**. The project
folder on disk can also be renamed to `ShopEase` after closing Android Studio;
then reopen that renamed folder.

## Demo limitations

This is a learning project, not a production commerce app. User credentials
are stored locally in the app database, so do not use real passwords or
personal information. There is no server, account recovery, checkout,
payment-processing, or synchronization between devices.
