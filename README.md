# WeatherPulse: Technical Documentation & Architecture Guide

WeatherPulse is a high-performance, immersive Android weather application built with modern Jetpack Compose and Clean Architecture principles.

---

## 🏗 App Architecture: "The Layered Approach"
The app follows the **MVVM (Model-View-ViewModel)** pattern combined with a **Repository Pattern** to ensure a strict separation of concerns.

### 1. UI Layer (Jetpack Compose)
- **Declarative UI**: Built entirely in Kotlin, ensuring high performance and reactive updates.
- **State Collection**: Uses `StateFlow` to observe data changes. Only specific UI components are redrawn when data updates.
- **Immersive Background**: Uses a dynamic `Box` layout with `AsyncImage` (Coil) to display backgrounds based on current weather.
- **Custom Graphics**: Includes a `Canvas`-based Sunrise/Sunset chart for precision visualization.

### 2. ViewModel Layer
- **State Management**: The `WeatherViewModel` acts as the single source of truth. It survives configuration changes like screen rotations.
- **Coroutines**: Uses `viewModelScope` to perform network requests on background threads, ensuring a lag-free UI.

### 3. Data Layer (Retrofit & Moshi)
- **Repository Pattern**: `WeatherRepository` handles all data fetching logic, decoupling the UI from the networking details.
- **API Mapping**: Uses **Moshi** for automatic JSON-to-Kotlin object mapping from the OpenWeatherMap API.

---

## 🚀 Step-by-Step Build Process
1.  **Infrastructure**: Configured dependencies (Retrofit, Compose, Coil) in `libs.versions.toml`.
2.  **Model Definition**: Created `WeatherData.kt` to match the OpenWeatherMap API structure.
3.  **Networking**: Implemented `WeatherApiService` and `WeatherRepository` to handle HTTP requests.
4.  **Logic Layer**: Built `WeatherViewModel` to manage loading, error, and data states.
5.  **UI Core**: Developed the main `WeatherScreen` with a search bar and location support.
6.  **Visual Polish**: Integrated full-screen background images and a custom adaptive icon.
7.  **Stability**: Configured Manifest permissions and handled location-service errors.

---

## 🏆 Modern Android Best Practices
- **Jetpack Compose**: Modern declarative UI.
- **Clean Architecture**: Separation of UI, Logic, and Data.
- **Kotlin 2.0**: Using the latest compiler for maximum performance.
- **Lifecycle Awareness**: Uses `collectAsState` to ensure data collection is safe and battery-efficient.
- **Material 3**: Google's latest design system for a premium look.

---

## 🔧 Troubleshooting "Red Files" (IDE Indexing)
If Android Studio shows red lines but the app **builds and runs successfully**:
1. **Sync Gradle**: Click the elephant icon in the top right.
2. **File -> Repair IDE**: Follow the prompts (Sync, then Re-index).
3. **File -> Invalidate Caches...**: Select all boxes and click **Invalidate and Restart**.

---

## 📈 Future Scalability
- **Offline Support**: Integrate **Room Database** to cache weather data.
- **Dependency Injection**: Implement **Hilt** as the project complexity grows.
- **Multi-City Support**: Add a "Favorites" list using a `LazyColumn`.
- **Advanced UI**: Integrate **Lottie** for animated weather effects.
