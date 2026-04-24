# Signature Maker

An Android app that lets you draw and save your digital signature.

## Features

- **Draw** your signature on a smooth canvas using your finger or stylus
- **Choose ink color**: black, blue, or red
- **Adjust stroke thickness** with a slider
- **Clear** the canvas to start over
- **Save** your signature as a PNG image to your device's Pictures gallery

## Requirements

- Android 5.0 (API 21) or higher

## Build

1. Open the project in Android Studio.
2. Sync Gradle and run on a device or emulator.

## Project Structure

```
app/src/main/
├── java/com/example/signaturemaker/
│   ├── MainActivity.java      # Main screen logic
│   └── SignatureView.java     # Custom drawing canvas
└── res/
    ├── layout/activity_main.xml
    ├── drawable/signature_canvas_background.xml
    └── values/{strings,colors,themes}.xml
```
