# MediTrack – Medicine Tracker

MediTrack is a simple yet practical Java desktop app that helps people track their medicine stock and daily dosage.

For anyone who takes medicines regularly especially those on fixed dosages, with chronic conditions, or managing medications for family members, it’s important to know how much stock you have left and when to refill.

With online ordering and pharmacy wait times, keeping track in advance can save you from running out unexpectedly. MediTrack makes this process easy: just add your medicines once with their current stock and daily dosage, and it will automatically reduce the stock over time, send you reminders, and warn you when it’s time to restock.


## What it does

- Add medicines with their stock and daily dosage
- Edit medicine details (name, dosage, stock, etc.)
- Delete medicines you no longer take
- Set daily reminders for taking medicine
- Automatic stock reduction based on daily usage
- Low stock alerts (10 days or less remaining)

## Screenshots

- *Main Dashboard*  
  ![Main Dashboard](screenshots/screenshot_dashboard.png)

- *Add Medicine Window*  
  ![Add Medicine Window](screenshots/screenshot_add_medicine.png)

- *Low Stock Warning*  
  ![Low Stock Warning](screenshots/screenshot_low_stock.png)

- *Reminder Popup*  
  ![Reminder Popup](screenshots/screenshot_reminder.png)


## Why it’s useful

- Helps people on fixed daily dosages plan ahead for refills
- Ideal for elderly users or caregivers managing multiple medications
- Avoids last-minute panic when medicines run out
- Encourages consistent medicine adherence for better health outcomes
- Works offline, so you’re not dependent on an internet connection


## How to run

1. Make sure you have Java installed 


2. Compile:

   `javac -cp . src/main/java/org/example/.java src/main/java/org/example/model/.java`


3. Run:

   `java -cp src/main/java org.example.Main`


## Features

- Simple Swing GUI.
- Data persistence (medicines.dat file) between runs.
- Reminder popups at set times.
- Low stock warnings (10 days threshold).
- Automatic stock reduction when days pass.


## What I learned

- Java Swing for GUI programming
- File I/O with serialization
- Working with dates and times
- Object-oriented programming with getters/setters
- Event handling for buttons


## Possible Future Improvements:

- Make a portable JAR version for easier installation
- Improve UI by converting from Swing to JavaFX for a modern look
- Add background service so reminders work without keeping the app minimized
