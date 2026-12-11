# PresU Archive

**Every project, every batch. Kept in one place.**

PresU Archive is an Android app where President University students store the projects they made on campus:
apps, IoT devices, food & beverage products, perfumes, fashion lines, research, social projects and more.
After a class or competition ends, project work usually disappears into personal laptops and group chats.
PresU Archive keeps each project in one searchable place: what it is, its category, how far it got,
who built it, the team size, the year and a link to its files.

Mobile Application Development final project, Semester 20261.

## Features
- Register and log in with email and password (Firebase Authentication)
- Explore every public project, with search and category filter chips
- My Projects: your own archive, public and private, filterable
- Add / edit / delete projects (owner only), with full validation
- Project detail with category-colored header, open the project link, share it to any app
- Profile with project stats per category, logout
- Data stored in Cloud Firestore, updated live

## Course requirements → where they are
| Requirement | Where |
|---|---|
| Activity | 6 Activities: `SplashActivity`, `LoginActivity`, `RegisterActivity`, `MainActivity`, `AddEditProjectActivity`, `ProjectDetailActivity` |
| Intent (explicit) | Screen to screen, e.g. `ExploreFragment.openDetail()` passes `EXTRA_PROJECT_ID` |
| Intent (implicit) | `ProjectDetailActivity.openLink()` (`ACTION_VIEW`) and `shareProject()` (`ACTION_SEND`) |
| Form: text input | `RegisterActivity` (name, email), `AddEditProjectActivity` (title, description, …) |
| Form: password input | `RegisterActivity` (password + confirm), `LoginActivity` |
| Form: Spinner | Study program (`RegisterActivity`), category (`AddEditProjectActivity`) |
| Form: Checkbox / RadioButton | Student/Alumni radio + terms checkbox (`RegisterActivity`); stage radio + public/award checkboxes (`AddEditProjectActivity`) |
| Form: Button | Every form |
| Form: SeekBar | Semester 1–14 (`RegisterActivity`), team size 1–10 (`AddEditProjectActivity`) |
| Database | Firebase Authentication + Cloud Firestore (`data/FirestoreRepository.java`) |
| Also used | Fragments + bottom navigation, RecyclerView, SharedPreferences, lifecycle logging |

> `RegisterActivity` alone contains all six form components.

## Tech
Java · XML layouts · Material Components 3 · Firebase Auth · Cloud Firestore · RecyclerView ·
minSdk 24 · targetSdk 36

> The code package stays `com.example.nextbatch` (the app's first working name), because Firebase is registered with it.

## Run it
1. Clone this repo and open it in Android Studio.
2. Follow [FIREBASE_SETUP.md](FIREBASE_SETUP.md) to connect your own Firebase project
   (`app/google-services.json` + Firestore rules).
3. Run on an emulator or phone.

## Project structure
```
app/src/main/java/com/example/nextbatch/
├── BaseActivity.java            lifecycle logging + edge-to-edge insets
├── SplashActivity.java          logo, then Login or Main
├── LoginActivity.java           Firebase sign in, "remember email"
├── RegisterActivity.java        the full form, creates account + users/{uid}
├── MainActivity.java            bottom navigation hosting 3 fragments
├── AddEditProjectActivity.java  add / edit form
├── ProjectDetailActivity.java   detail, open link, share, edit, delete
├── fragment/                    ExploreFragment, MyProjectsFragment, ProfileFragment
├── adapter/                     ProjectAdapter (RecyclerView), HintSpinnerAdapter
├── data/FirestoreRepository.java all Firestore reads/writes
├── model/                       ProjectModel, UserModel
└── util/                        Prefs (SharedPreferences), CategoryStyle, FirebaseErrors
```

## Firestore data
```
users/{uid}        name, email, studyProgram, role, semester, createdAt
projects/{autoId}  title, description, category, course, year, stage, teamSize,
                   publicProject, wonCompetition, link,
                   ownerUid, ownerName, createdAt, updatedAt
```
Security rules: [`firestore.rules`](firestore.rules).

## Team
| Name | Student ID | Role |
|---|---|---|
| _(name)_ | _(NIM)_ | |
| _(name)_ | _(NIM)_ | |
| _(name)_ | _(NIM)_ | |
