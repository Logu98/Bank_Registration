# Bank Registration App

![Bank Registration UI](screenshots/bank_registration_ui.png)

A professional Android application designed for a seamless bank registration experience. This project demonstrates modern Android development practices, focusing on a clean UI, reactive state management, and robust input validation.

## 🚀 Features

- **MVVM Architecture**: Clean separation of concerns between the UI (Activity) and business logic (ViewModel).
- **Reactive UI with Kotlin Flow**: Real-time validation feedback using StateFlow and SharedFlow.
- **Granular Validation UI**: 
    - Individual date input boxes (Day, Month, Year) highlight in red only when their specific values are invalid.
    - "Next" button automatically enables/disables based on the overall form validity.
    - Minimalist design: Error states use red borders without distracting icons or hint text.
- **Custom Branding**: 
    - Professional bank logo adaptive app icon.
    - Brand-consistent color palette (Primary Purple).
- **Smart Navigation**: Automatic focus shifting between PAN and Date fields for faster input.

## 🛠 Tech Stack

- **Language**: Kotlin
- **UI Framework**: Material Components for Android
- **Concurrency**: Kotlin Coroutines & Flow
- **Architecture**: MVVM (Model-View-ViewModel)
- **View Binding**: Safe and efficient UI component interaction.

## 📝 Validation Logic

### PAN Number
- Validates against a standard 10-character alphanumeric pattern.

### Birthdate
- **Granular Error Tracking**:
    - **Day**: Validates 1-31 and checks compatibility with the selected month/year (e.g., Feb 29 logic).
    - **Month**: Validates 1-12 and prevents future month selection for the current year.
    - **Year**: Validates a realistic range (1900 to current year).
- **Combination Check**: Ensures the resulting date is a valid calendar date.

## 📂 Project Structure

- `MainActivity.kt`: Handles UI interactions, lifecycle-aware data collection, and focus management.
- `RegistrationViewModel.kt`: Encapsulates all validation logic and exposes reactive state for the UI.
- `activity_main.xml`: Responsive ConstraintLayout-based UI.
- `ic_launcher_foreground.xml`: Custom vector-based bank logo.
