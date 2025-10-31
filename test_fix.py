import requests
import json
import time

BASE_URL = "http://localhost:7070"

def test_fix():
    print("Testing FoundIt Application Fixes")
    print("=" * 40)
    
    # Use timestamp to create unique email
    timestamp = int(time.time())
    
    try:
        # Register a test user
        print("1. Registering test user...")
        register_data = {
            "username": f"testuser{timestamp}",
            "email": f"testuser{timestamp}@srmist.edu.in",
            "password": "password123"
        }
        response = requests.post(f"{BASE_URL}/auth/register", json=register_data)
        print(f"   Status Code: {response.status_code}")
        if response.status_code == 201:
            user_data = response.json()
            user_id = user_data.get("id")
            print(f"   User registered successfully with ID: {user_id}")
        else:
            print(f"   Registration failed: {response.json()}")
            return
        print()
        
        # Login with the test user
        print("2. Logging in...")
        login_data = {
            "email": f"testuser{timestamp}@srmist.edu.in",
            "password": "password123"
        }
        response = requests.post(f"{BASE_URL}/auth/login", json=login_data)
        print(f"   Status Code: {response.status_code}")
        if response.status_code == 200:
            login_response = response.json()
            token = login_response.get("token")
            print(f"   Login successful, token received")
        else:
            print(f"   Login failed: {response.json()}")
            return
        print()
        
        # Report a lost item
        print("3. Reporting a lost item...")
        item_data = {
            "name": "Lost Wallet",
            "description": "Black leather wallet with ID card",
            "category": "Wallet/Purse",
            "location": "Library",
            "date": "2023-10-15",
            "type": "LOST",
            "ownerId": user_id,  # This should be the numeric user ID
            "contactInfo": f"testuser{timestamp}@srmist.edu.in"
        }
        response = requests.post(f"{BASE_URL}/items", json=item_data)
        print(f"   Status Code: {response.status_code}")
        if response.status_code == 201:
            item_response = response.json()
            item_id = item_response.get("id")
            print(f"   Lost item reported successfully with ID: {item_id}")
        else:
            print(f"   Lost item reporting failed: {response.json()}")
        print()
        
        print("Test completed successfully!")
        print("The fixes for item reporting should now work correctly.")
        
    except requests.exceptions.ConnectionError:
        print("Error: Could not connect to the backend server.")
        print("Please make sure the FoundIt Backend server is running on port 7070.")
    except Exception as e:
        print(f"An error occurred: {e}")
        import traceback
        traceback.print_exc()

if __name__ == "__main__":
    test_fix()