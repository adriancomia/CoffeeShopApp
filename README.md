# CoffeeShopApp

BrewHaven is a native Android e-commerce application built with Kotlin and Firebase. Designed with a warm, vintage aesthetic, the app handles the complete user journey—from product discovery and cart management to real-time delivery tracking using geospatial maps.

## Screenshots

| Home / Explorer | Product Details | Cart & Checkout |
| :---: | :---: | :---: |
| <img src="./screenshots/homescreen.png" width="250"/> | <img src="./screenshots/orderscreen.png" width="250"/> | <img src="./screenshots/cartscreen.png" width="250"/> |

| Wishlist | Location Picker | Live Tracking |
| :---: | :---: | :---: |
| <img src="./screenshots/wishlistscreen.png" width="250"/> | <img src="./screenshots/locationscreen.png" width="250"/> | <img src="./screenshots/trackorder%20screen.png" width="250"/> |

| My Orders | | |
| :---: | :---: | :---: |
| <img src="./screenshots/myorderscreen.png" width="250"/> | | |
## Key Features

**Authentication & User Profiles**
* **Dual Sign-in:** Secure login via Email/Password and Mobile OTP (Firebase Auth).
* **Profile Management:** Edit personal details and manage saved delivery addresses.
* **Smart Avatars:** Auto-generates user avatars using initials if no photo is provided.

**Ordering System**
* **Dynamic Menu:** Fetches coffee categories and popular items from Firebase Realtime Database.
* **Customization:** Select sizes (Small, Medium, Large) with dynamic price calculations.
* **Smart Cart:** Uses local storage (`SharedPreferences`) to handle quantity adjustments and auto-removal of items.
* **Wishlist:** Save favorite items for quick access later.

**Location & Tracking**
* **Interactive Map Picker:** Pin exact delivery locations using OSMDroid.
* **Geofencing:** Validates if the delivery address is within the store's 15km delivery radius.
* **Real-Time Tracking:** Simulates a delivery driver with a live map route drawn from the store to the user's pinned location using OSRM Routing.

**Order Management**
* **Status Tracking:** Monitor Active vs. Completed orders.
* **Order History:** Full transaction history stored securely in Cloud Firestore.

## Tech Stack

* **Language:** Kotlin
* **Architecture:** MVVM (Model-View-ViewModel)
* **Backend:**
    * Firebase Authentication
    * Firebase Realtime Database (Menu Data)
    * Cloud Firestore (User Data & Orders)
* **Mapping & Location:**
    * OSMDroid (OpenStreetMap implementation; no API Key required)
    * Google Location Services (FusedLocationProvider)
    * OSRM API (Road Navigation/Routing)
* **UI/UX:**
    * XML Layouts with ViewBinding
    * Material Design Components
    * Glide (Image Loading)

## How to Run

1.  **Clone the repository**
    ```bash
    git clone https://github.com/adriancomia/CoffeeShopApp.git
    ```
2.  **Firebase Setup**
    * Create a new project at [console.firebase.google.com](https://console.firebase.google.com/).
    * Enable Authentication (Email/Password and Phone), Realtime Database, and Firestore.
    * Download your `google-services.json` file and place it in the `app/` directory of the cloned project.
3.  **Build and Run**
    * Open the project in Android Studio (Ladybug or newer recommended).
    * Sync the Gradle files.
    * Run the app on an emulator or a physical device.

## Author

**Adrian Comia**
A solo final project for IPT102. Built as a comprehensive demonstration of full-stack Android development, featuring hands-on implementation of CRUD operations, geospatial map tracking, and backend data management.