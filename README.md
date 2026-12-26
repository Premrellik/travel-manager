# Travel Manager - Native Android Travel Business App (Phase 1)

A complete native Android application built in **Java** and **Android XML layouts** for managing drivers, cars, and car owners for a travel business with persistent on-device SQLite storage via Android Jetpack Room.

---

## 1. Architecture & Design Patterns

The application follows the recommended **Android Architecture Components** and **MVVM (Model-View-ViewModel)** clean architecture pattern:

- **UI Layer (`com.example.ui`)**:
  - `MainActivity`: Host activity managing the Material Components Navigation Drawer with expandable sections (`REGISTRATION` and `RECORDS`) and system back navigation.
  - `DriverRegistrationFragment`: Handles driver registration and editing with real-time validation and duplicate phone warnings.
  - `CarRegistrationFragment`: Handles car registration with a dynamic owner subform (disabled by default, with new owner registration or existing owner linking).
  - `DriverRecordsFragment`: Live searchable list of drivers with detail inspection, editing, and safe deletion.
  - `CarRecordsFragment`: Searchable list of cars with associated owner status, detail view, editing, and deletion (preserving owner records).
  - `OwnerRecordsFragment`: Searchable list of owners with associated car counts, detail view, editing, and safe deletion workflows (unlink cars or reassign cars).
  - `adapter/`: Efficient `RecyclerView.Adapter` implementations using `DiffUtil` for smooth list animations.

- **ViewModel Layer (`com.example.viewmodel`)**:
  - `DriverViewModel`, `CarViewModel`, `OwnerViewModel`: Maintain UI state, reactively bridge database queries via `Transformations.switchMap`, and survive configuration changes.

- **Repository Layer (`com.example.data.repository`)**:
  - `TravelRepository`: Central data gateway that coordinates Room DAO operations off the main UI thread via background thread pools.

- **Database Layer (`com.example.data.database`, `data.dao`, `data.entity`)**:
  - `AppDatabase`: Room database implementation with multi-table atomic `@Transaction` methods.
  - Entities: `Driver`, `Car`, `Owner`.
  - DAOs: `DriverDao`, `CarDao`, `OwnerDao`.

- **Validation Layer (`com.example.validation`)**:
  - `ValidationUtils`: Reusable, centralized business logic rules for input trimming, age bounds, experience constraints, phone number formats, and valid vehicle model years.

---

## 2. Database Schema & Relationships

### Driver Entity (`Driver` table)
- `driverId` (INTEGER, Primary Key, Auto-generate)
- `name` (TEXT, Not Null)
- `age` (INTEGER, 18-80)
- `experience` (INTEGER, non-negative, <= age - 16)
- `location` (TEXT, Not Null)
- `phoneNumber` (TEXT, Not Null, Indexed)
- `createdAt` (INTEGER)
- `updatedAt` (INTEGER)
*Note: Driver records are completely independent with zero foreign keys to Cars or Owners.*

### Owner Entity (`Owner` table)
- `ownerId` (INTEGER, Primary Key, Auto-generate)
- `ownerName` (TEXT, Not Null)
- `phoneNumber` (TEXT, Not Null, Indexed)
- `age` (INTEGER, Nullable, 18-120)
- `location` (TEXT, Not Null)
- `createdAt` (INTEGER)
- `updatedAt` (INTEGER)

### Car Entity (`Car` table)
- `carId` (INTEGER, Primary Key, Auto-generate)
- `carName` (TEXT, Not Null)
- `modelYear` (INTEGER, 1980 to Current Year + 1)
- `location` (TEXT, Not Null)
- `ownerId` (INTEGER, Nullable, Foreign Key referencing `Owner(ownerId)` on delete `SET_NULL`, Indexed)
- `createdAt` (INTEGER)
- `updatedAt` (INTEGER)

### Relationship Rules
1. **One-to-Many**: One Owner can have multiple Cars.
2. **Zero-or-One**: A Car can have either one associated Owner or zero (owner is NULL).
3. **No Cascading Destruction**: Deleting a Car never deletes its Owner. Deleting an Owner with associated cars requires either unlinking the cars or reassigning them to another owner.

---

## 3. Key Features

1. **Material Navigation Drawer**:
   - Expandable sections: `REGISTRATION` (Driver Registration, Car Registration) and `RECORDS` (Driver Records, Car Records, Owner Records).
   - Dynamic destination title and active menu item highlighting.

2. **Car Registration with Dynamic Subform**:
   - "Register Car Owner Details" checkbox is **OFF** by default.
   - When OFF, owner fields are disabled and visually dimmed, inputs are ignored, and saving creates only the car.
   - When ON, subform is enabled with choice to register a new owner or link an existing owner.
   - Atomic transaction when registering a car with a new owner.

3. **Search & Filtering**:
   - Real-time partial, case-insensitive text search across all relevant fields.
   - Empty database states distinct from empty search result states.

4. **Safe Deletion Handling**:
   - Confirmation dialogs for all deletions.
   - Owners with associated cars cannot be silently deleted; users are guided to either unlink or reassign cars.

5. **Local Data Persistence**:
   - 100% offline, persistent on-device SQLite database via Room. No internet or backend required.

---

## 4. How to Build & Run

### Prerequisites
- Android Studio Ladybug / Meerkat or later.
- Android SDK 36 (minSdk 24).
- JDK 17.

### Build Steps
1. Clone or open the project folder in Android Studio.
2. Run standard Gradle sync.
3. Build the APK:
   ```bash
   gradle assembleDebug
   ```
4. Run Unit & Robolectric tests:
   ```bash
   gradle testDebugUnitTest
   ```
5. Launch the app on an Android Emulator or physical device from Android Studio.
