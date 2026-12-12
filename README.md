# Project JAGGU — Android starter MVP

A first offline-first Android prototype for Jagan. It uses Kotlin + Jetpack Compose.

## Included in this first version
- Personalised home dashboard and daily reminder
- Add, complete and delete tasks
- Mood check-in
- Private journal note
- English sentence practice area
- Skill goal and daily business-thinking prompt
- Editable appreciation message
- Four personal photos displayed in a swipeable memory strip
- Original Tamil-style playful meme cards and uplifting happy bites

## Run it
1. Install Android Studio (current stable version).
2. Open this `ProjectJAGGU` folder in Android Studio.
3. Allow Gradle sync to finish. Use JDK 17.
4. Run on an Android emulator or connect an Android phone with USB debugging enabled.
5. App label: Project JAGGU.

## Data and privacy in this prototype
Tasks, mood, journal, skill goal and appreciation note are stored locally in SharedPreferences on the device. There is no login, cloud sync, analytics, or AI connection in this MVP. Uninstalling the app or clearing its storage can erase this data. The English practice text is currently an input area, not an AI grammar checker. The smile-corner memes and happy bites are starter content, not a live news feed.

## Before sharing with Jagan
- Replace the starter appreciation note with a message you are comfortable sharing.
- Add his chosen profile photo only after he agrees.
- Test the app on a real device.
- Decide whether he wants local-only storage or encrypted account-based sync.

## Next build milestones
1. Add edit/reorder, dates, priorities and reminders to tasks.
2. Add English feedback and conversational support through a carefully designed AI service.
3. Add photo picker, profile customisation and birthday celebration.
4. Add encrypted backup/sync, export and delete controls.
5. Add accessibility, tests, privacy policy and release signing before Play Store distribution.

This is a starter project, not a Play Store-ready release.

## Personal photos
The four photos supplied for this project are bundled in `app/src/main/res/drawable-nodpi/` and shown in the home screen memory strip. They remain inside the app package; they are not uploaded to a server.
