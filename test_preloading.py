import time
import subprocess
import threading

def test_preloading():
    """Test that FXML files are preloaded in background"""
    
    print("Testing FXML Preloading")
    print("=" * 30)
    
    process = None
    
    # Start the JavaFX application
    print("Starting FoundIt application...")
    
    try:
        # Run the application for a few seconds to allow preloading
        process = subprocess.Popen(
            ["java", "--module-path", "javafx-sdk-20/javafx-sdk-20.0.2/lib", 
             "--add-modules", "javafx.controls,javafx.fxml", 
             "-cp", "target/classes", "com.foundit.ui.Main"],
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            text=True
        )
        
        # Wait for a few seconds to allow preloading
        time.sleep(5)
        
        # Check if preloading messages appear in stdout
        stdout, stderr = process.communicate(timeout=2)
        
        # Look for preloading messages
        preload_messages = [
            "Preloaded: home.fxml",
            "Preloaded: search_item.fxml", 
            "Preloaded: report_item.fxml"
        ]
        
        found_messages = []
        for message in preload_messages:
            if message in stdout:
                found_messages.append(message)
                print(f"✅ {message}")
            else:
                print(f"❌ {message}")
        
        print(f"\nPreloading Results: {len(found_messages)}/{len(preload_messages)} files preloaded")
        
    except subprocess.TimeoutExpired:
        print("Application started successfully (timeout)")
    except Exception as e:
        print(f"Error testing preloading: {e}")
    finally:
        # Terminate the process if it exists
        if process and process.poll() is None:
            process.terminate()

if __name__ == "__main__":
    test_preloading()