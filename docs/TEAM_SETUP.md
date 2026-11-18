# NutriCent Team Setup Guide

## 1. Project Requirements

- Android Studio
- JDK 11 or compatible Gradle JDK
- Kotlin 2.2.10
- Android SDK 37
- Git

## 2. Clone Repository

Clone the NutriCent GitHub repository.

Open the project in Android Studio.

Wait until Gradle Sync is completed.

## 3. Supabase Configuration

Create a local.properties file in the root project directory.

Add:

SUPABASE_URL = https://uqabwkuzfjwbtmcroutj.supabase.co

SUPABASE_PUBLISHABLE_KEY = sb_publishable_S8mTLpbZk-0g2xeua4pPTw_sU6te7gS 

Do not commit local.properties to GitHub.

## 4. Database Architecture

The project uses:

- Room Database for local storage.
- Supabase for cloud storage.
- Repository Pattern for data access.
- WorkManager for synchronization.

## 5. Development Rules

- Do not create a separate database.
- Do not create another Supabase client.
- Do not modify database Entity without approval.
- Use the shared Repository.
- Use Supabase Auth user ID as userId.
- Keep UI and database logic separated.

## 6. Team Responsibilities

- Database and Integration: Database owner
- Home Dashboard: Home developer
- Journal: Journal developer
- Scanner and Detail: Scanner developer

## 7. Git Workflow

Each developer works on their own feature branch.

Submit changes through Pull Requests.

Do not directly modify the main branch.