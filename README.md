# VitalTrack — Personal Health Tracker

VitalTrack is a Java Swing desktop application for recording and exploring personal wellness information. The interface includes a dashboard and separate views for health records, goals, insights, streaks, challenges, food, analytics, and alerts.

## Features represented in the codebase

- Dashboard-style desktop UI with dark theme
- Add and view health records
- Goal tracking
- Streaks and challenge tracking
- Food/nutrition data loading from CSV files, with sample-data fallback
- Analytics, correlation insights, heatmap panel, and alerts

This is a student software project and is not a medical device or a substitute for professional medical advice.

## Technology

- Java
- Swing/AWT for the desktop interface
- Java collections and date/time utilities
- CSV-based nutrition-data loading

No third-party Java libraries are apparent from the top-level source imports.

## Run locally

Install a JDK, clone/download the repository, and open a terminal in the directory containing the Java files.

Compile the source files:

```bash
javac *.java
```

Run the desktop application:

```bash
java VitalTrack
```

If compilation fails, confirm that the JDK is installed and that all source files are in the same directory.

## Nutrition data setup

The nutrition loader can read CSV files from a folder. The current source sets a machine-specific folder path in `HealthManager.java`; on another computer, that path may not exist. The application has a sample-data fallback, but for real nutrition data you will need to configure the path to a folder containing supported CSV files.

## Project structure

The repository keeps the application and supporting classes at the top level, including classes for health records, goals, nutrition data, alerts, streaks, challenges, correlations, and weekly reporting.

## Project status

This README documents the existing codebase. It does not claim that the application has been fully tested across machines or that the health-related calculations have been clinically validated.
