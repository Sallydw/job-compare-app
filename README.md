# Job Comparison Android App

A mobile application that helps users compare job offers using customizable weighted scoring criteria. The app allows users to enter their current job and multiple job offers, then ranks them based on user-defined weights for factors like salary, benefits, location, and work-life balance.

## Features

- **Current Job Management**: Enter and manage your current employment details
- **Job Offers**: Add, edit, and manage multiple job offers
- **Customizable Comparison**: Set custom weights (0-9) for comparison factors:
  - Salary
  - Signing bonus
  - Retirement benefits (401k matching)
  - Time off
  - Allowable leave
  - Telework days
- **Cost of Living Adjustment**: Automatically adjusts salary and bonus calculations based on location's cost of living index
- **Ranked Listings**: View all jobs ranked by weighted score
- **Side-by-Side Comparison**: Compare two jobs side-by-side with detailed breakdown
- **Persistent Storage**: SQLite database for data persistence

## Technologies

- **Language**: Java
- **Platform**: Android (minSdk 34, targetSdk 34)
- **Database**: SQLite via Android Room (or custom SQLite helper)
- **UI**: Material Design components
- **Architecture**: MVC pattern with separation of concerns

## Project Structure

```
app/
├── src/
│   ├── main/
│   │   ├── java/com/sallywang/jobcompare/
│   │   │   ├── MainActivity.java          # Main navigation screen
│   │   │   ├── JobManager.java            # Business logic and data management
│   │   │   ├── Job.java                   # Data model
│   │   │   ├── JobRankUtility.java        # Scoring and ranking algorithms
│   │   │   ├── ComparisonSettings.java    # User preference weights
│   │   │   ├── JobDatabaseHelper.java     # Database operations
│   │   │   └── [UI Activities]            # Various activity screens
│   │   └── res/                           # Layouts, strings, drawables
│   └── test/                              # Unit tests
└── build.gradle                           # Build configuration
```

## Key Components

### JobManager
Central business logic component that manages:
- Current job and job offers
- Job ranking calculations
- Comparison operations
- Data persistence

### JobRankUtility
Utility class that calculates weighted scores using the formula:
```
Score = (Salary × Weight) + (Bonus × Weight) + (401k Match × Weight) + 
        (Time Off × Weight) + (Allowable Leave × Weight) + (Telework × Weight)
```

All values are adjusted for cost of living before calculation.

### ComparisonSettings
Stores user-defined weights for each comparison factor. Weights range from 0-9, allowing users to prioritize factors that matter most to them.

## Installation

1. Clone this repository
2. Open in Android Studio
3. Sync Gradle dependencies
4. Build and run on an Android device or emulator (API 34+)

## Usage

1. **Set Comparison Weights**: Navigate to Settings to adjust weights for each comparison factor
2. **Enter Current Job**: Add your current employment details
3. **Add Job Offers**: Enter details for job offers you're considering
4. **View Rankings**: See all jobs ranked by weighted score
5. **Compare Jobs**: Select two jobs to view a detailed side-by-side comparison

## Testing

The project includes comprehensive unit tests and integration tests covering:
- Job ranking calculations
- Data persistence
- UI components
- Business logic

Run tests using:
```bash
./gradlew test
./gradlew connectedAndroidTest
```

## Design Decisions

- **Single User Model**: Designed for personal use, storing data locally on device
- **Weighted Scoring**: Provides flexibility for users with different priorities
- **Cost of Living Adjustment**: Ensures fair comparison across different geographic locations
- **SQLite Storage**: Lightweight, local database suitable for personal job data

## Future Enhancements

Potential improvements could include:
- Cloud sync across devices
- Export comparison data
- Salary market data integration
- Historical offer tracking

## License

This project is available for personal use and portfolio purposes.

