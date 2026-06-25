# Android Project Setup Guide

## Prerequisites

Before running the project, ensure you have:

- Android Studio installed
- A valid Gemini API Key
- An Android Emulator or physical Android device

## Getting Started

### 1. Open the Project

1. Launch Android Studio.
2. Click **Open**.
3. Select the project directory and open it.

### 2. Allow Project Import

- Wait for Android Studio to import the project.
- If Android Studio suggests fixes for compatibility issues, click **Apply** or **Update** as recommended.

### 3. Configure Environment Variables

1. Create a file named `.env` in the project's root directory.
2. Add your Gemini API key:

```env
GEMINI_API_KEY=your_gemini_api_key_here
