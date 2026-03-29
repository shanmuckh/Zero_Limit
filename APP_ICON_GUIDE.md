# How to Add an App Icon in Android Studio

## Method 1: Using Image Asset Studio (Recommended)

1. **Open Image Asset Studio**
   - In Android Studio, right-click the `res` folder
   - Select **New → Image Asset**

2. **Configure the Icon**
   - **Icon Type:** Choose `Launcher Icons (Adaptive and Legacy)`
   - **Name:** Keep as `ic_launcher` (or choose another name)
   - **Foreground Layer:** 
     - Use an image file (PNG, JPG, or SVG)
     - Or use **Clipart** for built-in icons
     - Or use **Text** (e.g., "MvM" for Me vs Me)
   - **Background Layer:** Set a solid color (e.g., `#000000` or `#7e22ce` for purple)
   - **Trim:** Leave unchecked
   - **Resize:** Adjust as needed (typically 100–120%)

3. **Preview and Finish**
   - Check the preview in different shapes (circle, squircle, etc.)
   - Click **Next** → **Finish**
   - Android Studio will generate all required sizes (mipmap-mdpi, hdpi, xhdpi, xxhdpi, xxxhdpi)

## Method 2: Replace Existing Icon Files Manually

1. Navigate to:
   - `app/src/main/res/mipmap-hdpi/`
   - `app/src/main/res/mipmap-mdpi/`
   - `app/src/main/res/mipmap-xhdpi/`
   - `app/src/main/res/mipmap-xxhdpi/`
   - `app/src/main/res/mipmap-xxxhdpi/`

2. Replace `ic_launcher.png` and `ic_launcher_round.png` in each folder with your icon at the correct size:
   - mdpi: 48×48 px
   - hdpi: 72×72 px
   - xhdpi: 96×96 px
   - xxhdpi: 144×144 px
   - xxxhdpi: 192×192 px

## Quick Tip for "Me vs Me"

For a simple text-based icon: In Image Asset Studio, use **Text** with "MvM" or "M" in a bold font, on a purple (#7e22ce) or black (#000000) background.
