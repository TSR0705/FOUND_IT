def test_theme_tokens():
    """Test that theme tokens are properly defined"""
    
    # Define the expected theme tokens
    expected_tokens = {
        # Color tokens
        "primary": "#4CAF50",
        "primary-hover": "#45a049",
        "secondary": "#2196F3",
        "secondary-hover": "#0b7dda",
        "warning": "#ff9800",
        "warning-hover": "#e68a00",
        "danger": "#f44336",
        "danger-hover": "#d32f2f",
        "background": "#f4f4f4",
        "surface": "white",
        "text-primary": "#333",
        "text-secondary": "#555",
        "text-disabled": "#999",
        "border": "#ccc",
        "border-light": "#eee",
        
        # Radius tokens
        "radius-small": "4px",
        "radius-medium": "10px",
        "radius-large": "20px",
        
        # Shadow tokens
        "shadow-small": "dropshadow(gaussian, rgba(0,0,0,0.05), 2, 0, 0, 0)",
        "shadow-medium": "dropshadow(gaussian, rgba(0,0,0,0.1), 4, 0, 1, 1)",
        "shadow-large": "dropshadow(gaussian, rgba(0,0,0,0.15), 8, 0, 2, 2)",
        "shadow-hover": "dropshadow(gaussian, rgba(0,0,0,0.2), 6, 0, 1, 1)"
    }
    
    print("Testing Theme Tokens")
    print("=" * 30)
    
    # Read the CSS file
    try:
        with open("src/main/resources/css/styles.css", "r") as f:
            css_content = f.read()
    except FileNotFoundError:
        print("❌ CSS file not found")
        return
    
    # Check that all tokens are defined
    missing_tokens = []
    found_tokens = 0
    
    for token_name, expected_value in expected_tokens.items():
        token_definition = f"-fx-{token_name}: {expected_value}"
        if token_definition in css_content:
            print(f"✅ {token_name}: Found")
            found_tokens += 1
        else:
            print(f"❌ {token_name}: Missing")
            missing_tokens.append(token_name)
    
    print(f"\nResults: {found_tokens}/{len(expected_tokens)} tokens found")
    
    if missing_tokens:
        print(f"Missing tokens: {', '.join(missing_tokens)}")
    else:
        print("✅ All theme tokens are properly defined!")
    
    # Test dark theme
    print("\nTesting Dark Theme")
    print("-" * 20)
    
    try:
        with open("src/main/resources/css/dark-theme.css", "r") as f:
            dark_css_content = f.read()
        print("✅ Dark theme file exists")
    except FileNotFoundError:
        print("❌ Dark theme file not found")
        return
    
    # Check that dark theme has the same structure
    dark_tokens_found = 0
    for token_name in expected_tokens.keys():
        if f"-fx-{token_name}:" in dark_css_content:
            dark_tokens_found += 1
    
    print(f"Dark theme tokens: {dark_tokens_found}/{len(expected_tokens)}")
    
    if dark_tokens_found == len(expected_tokens):
        print("✅ Dark theme has all required tokens!")
    else:
        print("❌ Dark theme is missing some tokens")

if __name__ == "__main__":
    test_theme_tokens()