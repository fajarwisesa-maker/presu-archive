# Firebase setup for PresU Archive (about 10 minutes)

The app needs your own Firebase project. Do these steps once.

## 1. Create the Firebase project
1. Open https://console.firebase.google.com and click **Create a project**.
2. Name it `PresU Archive` (any name works). Google Analytics is optional.

## 2. Add the Android app
1. In the project overview click the **Android** icon.
2. **Android package name:** `com.example.nextbatch` (must be exactly this).
3. Click **Register app**, then **Download google-services.json**.
4. Put the file here: `NextBatch/app/google-services.json`
   (next to `app/build.gradle.kts`). Skip the "Add Firebase SDK" step, it is already done.

## 3. Turn on Email/Password login
**Build → Authentication → Get started → Sign-in method → Email/Password → Enable → Save.**

## 4. Create the Firestore database
1. **Build → Firestore Database → Create database.**
2. Pick a location close to you (e.g. `asia-southeast2 (Jakarta)`), start in **production mode**.
3. Open the **Rules** tab, delete everything, paste the contents of [`firestore.rules`](firestore.rules), click **Publish**.

## 5. Run
Open the `NextBatch` folder in Android Studio, wait for Gradle sync, press **Run ▶**.
Register a new account in the app; you should see it under Authentication → Users,
and a document in Firestore → `users`.

### Troubleshooting
| Problem | Fix |
|---|---|
| Build error: *File google-services.json is missing* | Step 2.4: the file must be in `app/`. |
| Build error: *No matching client found for package name* | The package name in Firebase is not `com.example.nextbatch`. Add another Android app with the right name and download the new file. |
| Toast says *PERMISSION_DENIED* | The rules in step 4.3 were not published. |
| Login says *Something went wrong … CONFIGURATION_NOT_FOUND* | Email/Password sign-in is not enabled (step 3). |
