# FinMate 💰

### A Personal Finance Companion for Android

---

## Overview

FinMate is a lightweight and intuitive personal finance application designed to help users track income, monitor expenses, and gain meaningful insights into their spending behavior.

The goal of this project is to provide a balance between simplicity and functionality—avoiding the complexity of traditional finance tools while still delivering actionable insights.

This application was developed as part of a mobile development assignment, with a strong focus on usability, clean architecture, and practical design.

---

## Key Features

### Dashboard

* Displays total balance, income vs. expenses
* Category-wise expense distribution using a donut chart
* Weekly spending trends via bar charts
* Daily financial tips to promote better habits

---

### Transaction Management

* Add, edit, and delete transactions
* Supports both income and expense entries
* Categorization with optional notes
* Search and filter functionality

---

### Goals & Savings Tracking

* Create and manage savings goals
* Visual progress indicators with dynamic color states
* Gamified experience using an XP-based level system

---

### Insights & Analytics

* Savings rate calculation with visual feedback
* Category-wise spending breakdown
* Identification of top spending categories
* Contextual financial insights and recommendations

---

## Technology Stack

* **Language:** Kotlin
* **UI Framework:** Jetpack Compose (Material 3)
* **Architecture:** MVVM with Repository Pattern
* **Database:** Room (SQLite - offline storage)
* **State Management:** StateFlow with lifecycle-aware collection
* **Navigation:** Navigation Compose
* **Preferences Storage:** DataStore
* **Charts:** Custom-built using Compose Canvas

---

## Project Structure

```
com.example.finmate/
│
├── data/
│   ├── local/        # Entities, DAOs, Database
│   └── repository/   # Data layer
│
├── ui/
│   ├── screens/      # UI screens
│   ├── components/   # Reusable components
│   └── theme/        # Styling and themes
│
├── viewmodel/        # Business logic
├── navigation/       # Navigation graph
└── utils/            # Utility classes
```

---

## Getting Started

### Prerequisites

* Android Studio (Hedgehog or newer)
* Android SDK (API 26 or higher)

### Installation

1. Clone the repository
2. Open the project in Android Studio
3. Allow Gradle to sync dependencies
4. Run the application on an emulator or physical device

No API keys or backend setup are required. The app works entirely offline.

---

## Design Decisions

* **Offline-first approach:** All data is stored locally using Room
* **INR as default currency:** Designed primarily for Indian users
* **Simplified input flow:** No date picker for faster transaction entry
* **Custom charts:** Implemented using Canvas for better control and performance
* **System-based dark mode:** Automatically follows device settings
* **Adaptive UI:** Floating Action Button hides on scroll for improved usability

---

## Future Enhancements

* Date selection for transactions
* Data export (CSV/Excel support)
* Daily reminder notifications
* Multi-currency support
* Monthly comparison analytics
* Biometric authentication

---

## Dependencies

```kotlin
// UI
androidx.compose (BOM 2024.10.01)
androidx.navigation:navigation-compose:2.7.7
androidx.activity:activity-compose:1.9.3

// Database
androidx.room:room-runtime:2.6.1
androidx.room:room-ktx:2.6.1

// Lifecycle & State
androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7
androidx.lifecycle:lifecycle-runtime-compose:2.8.7

// Preferences
androidx.datastore:datastore-preferences:1.1.1

// Coroutines
org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1
```

---

## License

This project was developed for academic purposes and can be used as a reference for learning and development.

---

**FinMate** is designed to promote financial clarity through a simple, efficient, and user-friendly experience.
