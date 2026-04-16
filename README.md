# ☁ SkyVault — Android Weather App

A polished Android weather app using **WeatherAPI.com** and **Volley** to display real-time
weather for any city in the world.

---

## 📸 Features

| Feature | Details |
|---|---|
| 🌡 Temperature | Current temp in °C + feels-like |
| ☀️ Condition | Clear, Cloudy, Rainy, Snowy, Stormy, Foggy, etc. |
| 💧 Humidity | Percentage |
| 💨 Wind | Speed (kph) + direction |
| 👁️ Visibility | In km |
| 🔵 Pressure | Millibars |
| 🌧️ Precipitation | mm |
| ☀️ UV Index | With severity label |
| 📅 Date & Time | Formatted local date and time |
| 🌡 High / Low | Current temp vs. feels-like temp |


## 📁 Project Structure

```
WeatherApp/
├── app/
│   ├── build.gradle                          ← Volley dependency is here
│   └── src/main/
│       ├── AndroidManifest.xml               ← INTERNET permission
│       ├── java/com/example/weatherapp/
│       │   └── MainActivity.java             ← All app logic + API calls
│       └── res/
│           ├── layout/
│           │   ├── activity_main.xml         ← Main UI layout
│           │   └── stat_item.xml             ← Reusable stat card layout
│           ├── drawable/
│           │   ├── gradient_background.xml   ← Deep blue gradient bg
│           │   ├── edittext_background.xml   ← Frosted glass input
│           │   ├── button_background.xml     ← Blue search button
│           │   ├── badge_background.xml      ← Condition badge
│           │   └── stat_card_background.xml  ← Stats grid cards
│           └── values/
│               ├── strings.xml
│               └── themes.xml
├── build.gradle
├── settings.gradle
└── gradle.properties
```

