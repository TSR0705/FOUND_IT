# Theme Token Usage Demo

This document demonstrates how the theme tokens are used throughout the application.

## Button Components

### Primary Button
```css
.button {
    -fx-background-color: -fx-primary;      /* Uses primary color token */
    -fx-text-fill: -fx-surface;             /* Uses surface color token */
    -fx-font-weight: bold;
    -fx-background-radius: -fx-radius-large; /* Uses large radius token */
    -fx-border-radius: -fx-radius-large;     /* Uses large radius token */
    -fx-padding: 8px 16px;
    -fx-effect: -fx-shadow-medium;           /* Uses medium shadow token */
    -fx-cursor: hand;
}

.button:hover {
    -fx-background-color: -fx-primary-hover; /* Uses primary hover token */
    -fx-effect: -fx-shadow-hover;            /* Uses hover shadow token */
}
```

### Secondary Button
```css
.button-secondary {
    -fx-background-color: -fx-secondary;     /* Uses secondary color token */
}

.button-secondary:hover {
    -fx-background-color: -fx-secondary-hover; /* Uses secondary hover token */
}
```

## Input Components

### Text Field
```css
.text-field {
    -fx-border-color: -fx-border;           /* Uses border color token */
    -fx-border-radius: -fx-radius-medium;    /* Uses medium radius token */
    -fx-background-radius: -fx-radius-medium; /* Uses medium radius token */
    -fx-padding: 6px 10px;
    -fx-background-color: -fx-surface;       /* Uses surface color token */
}

.text-field:focused {
    -fx-border-color: -fx-primary;           /* Uses primary color token */
}
```

## Container Components

### Card Pane
```css
.card {
    -fx-background-color: -fx-surface;       /* Uses surface color token */
    -fx-background-radius: -fx-radius-medium; /* Uses medium radius token */
    -fx-border-radius: -fx-radius-medium;     /* Uses medium radius token */
    -fx-effect: -fx-shadow-large;            /* Uses large shadow token */
    -fx-padding: 15px;
    -fx-border-color: -fx-border-light;       /* Uses light border token */
    -fx-border-width: 1px;
}
```

## Status Components

### Lost Status
```css
.status-lost {
    -fx-background-color: #ffebee;           /* Specific color for lost status */
    -fx-text-fill: #c62828;                  /* Specific text color */
    -fx-border-color: #ffcdd2;               /* Specific border color */
    -fx-border-width: 1px;
    -fx-padding: 3px 8px;
    -fx-background-radius: -fx-radius-medium; /* Uses medium radius token */
    -fx-border-radius: -fx-radius-medium;     /* Uses medium radius token */
    -fx-font-weight: bold;
}
```

## Text Components

### Headers
```css
.header {
    -fx-font-size: 24px;
    -fx-font-weight: bold;
    -fx-text-fill: -fx-text-primary;         /* Uses primary text token */
}

.subheader {
    -fx-font-size: 18px;
    -fx-font-weight: bold;
    -fx-text-fill: -fx-text-secondary;       /* Uses secondary text token */
}
```

## Theme Switching

### Light Theme Tokens
```css
.root {
    -fx-primary: #4CAF50;
    -fx-background: #f4f4f4;
    -fx-surface: white;
    -fx-text-primary: #333;
    /* ... other tokens */
}
```

### Dark Theme Tokens
```css
.root {
    -fx-primary: #4CAF50;
    -fx-background: #121212;
    -fx-surface: #1e1e1e;
    -fx-text-primary: #ffffff;
    /* ... other tokens with dark values */
}
```

## Benefits of Token-Based Theming

1. **Consistency**: All components use the same tokens
2. **Maintainability**: Changes only need to be made in one place
3. **Scalability**: Easy to add new themes or color schemes
4. **Developer Experience**: Clear, semantic token names

## Example: Adding a New Theme

To add a new "blue" theme:

1. Create `blue-theme.css`:
```css
.root {
    -fx-primary: #2196F3;        /* Blue primary color */
    -fx-background: #e3f2fd;     /* Light blue background */
    -fx-surface: #ffffff;        /* White surface */
    /* ... other tokens */
}
```

2. Update ThemeManager:
```java
public enum Theme {
    LIGHT,
    DARK,
    BLUE  // Add new theme
}
```

3. The entire application will automatically use the new theme colors!

# Theme Service Demo

This document explains how to test the theme functionality implemented for the Lost and Found application.

## Theme Service Features

The ThemeService implementation includes:

1. **Theme Persistence**: Theme selection is automatically saved to `config.json`
2. **Theme Cycling**: Toggle between Light → Dark → High Contrast themes
3. **Automatic Loading**: Theme preference is loaded on application startup
4. **Accessibility**: High-contrast theme designed for better visibility

## Testing the Theme System

### Prerequisites

Make sure you have all the necessary dependencies in your classpath:
- JavaFX
- Gson library

### Running the Demo

1. Compile the application:
   ```
   javac --module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.fxml com/foundit/ui/ThemeDemo.java
   ```

2. Run the demo:
   ```
   java --module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.fxml com.foundit.ui.ThemeDemo
   ```

### Expected Behavior

1. When you first run the application, it will create a `config.json` file with the default theme (Light)
2. Clicking "Toggle Theme" cycles through:
   - Light Theme → Dark Theme
   - Dark Theme → High Contrast Theme
   - High Contrast Theme → Light Theme
3. The button text updates to indicate the next theme in the cycle
4. Theme selection is persisted between application restarts

## Theme Details

### Light Theme
- Clean, modern interface with light backgrounds
- Soft shadows and rounded corners
- Pleasant color scheme for general use

### Dark Theme
- Dark backgrounds with light text
- Reduced eye strain in low-light conditions
- Modern dark UI aesthetic

### High Contrast Theme
- Maximum contrast for accessibility
- Black backgrounds with white text
- Zero border radius for clarity
- Thick borders for element definition
- Designed to meet accessibility standards

## Configuration File

The theme preference is stored in `config.json` in the application root directory:

```json
{
  "theme": "LIGHT"
}
```

Valid theme values are:
- `LIGHT`
- `DARK`
- `HIGH_CONTRAST`

## Implementation Details

The ThemeService uses the singleton pattern to ensure consistent theme state across the application. It automatically handles:
- Loading theme preferences on startup
- Saving theme preferences when changed
- Applying CSS stylesheets to scenes
- Graceful error handling for missing or corrupt config files

## Troubleshooting

If themes don't appear to be working:
1. Check that all CSS files are in the correct location (`src/main/resources/css/`)
2. Verify that the `config.json` file has correct permissions
3. Ensure that JavaFX is properly configured in your runtime environment
