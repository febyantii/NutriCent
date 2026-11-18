# NutriCent Database Documentation

## 1. Project Information

- Application: NutriCent
- Platform: Android
- Programming Language: Kotlin
- UI Framework: Jetpack Compose
- Local Database: Room
- Cloud Database: Supabase
- Architecture: MVVM + Repository Pattern
- Database Architecture: Offline-First

## 2. Database Overview

NutriCent uses two database systems:

### Local Database
Room Database is used to store application data locally.

Functions:
- Store food logs
- Store user profiles
- Store weight history
- Support offline access

### Cloud Database
Supabase PostgreSQL is used to store user data online.

Functions:
- Store user profiles
- Store food logs
- Store food catalog
- Store weight history
- Support data synchronization

## 3. Database Tables

| Table | Description |
|---|---|
| profiles | User profile |
| food_logs | Food consumption history |
| food_catalog | Master food data |
| weight_logs | Weight history |
| budget_predictions | Optional budget predictions |

## 4. Security

- Supabase Authentication is used for user authentication.
- Row Level Security (RLS) protects user data.
- Users can only access their own personal records.
- Publishable Key is used by the Android application.
- Secret keys must never be stored in the application.

## 5. Synchronization

Room is the primary data source for the Android UI.

Supabase stores synchronized cloud data.

WorkManager handles background synchronization.

## 6. Project Package

com.nutricent.app