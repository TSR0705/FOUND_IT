import requests
import json
import time

BASE_URL = "http://localhost:7070"

def test_full_workflow():
    print("Testing Full Workflow")
    print("=" * 30)
    
    user_id = None
    
    try:
        # Step 1: Register a new user
        print("1. Registering user...")
        register_data = {
            "username": "testuser",
            "email": "testuser@srmist.edu.in",
            "password": "password123"
        }
        response = requests.post(f"{BASE_URL}/auth/register", json=register_data)
        print(f"   Status: {response.status_code}")
        if response.status_code == 201:
            user_data = response.json()
            user_id = user_data["id"]
            print(f"   Success! User ID: {user_id}")
        else:
            print(f"   Failed: {response.json()}")
            return
        print()
        
        # Step 2: Login
        print("2. Logging in...")
        login_data = {
            "email": "testuser@srmist.edu.in",
            "password": "password123"
        }
        response = requests.post(f"{BASE_URL}/auth/login", json=login_data)
        print(f"   Status: {response.status_code}")
        if response.status_code == 200:
            user_data = response.json()
            print(f"   Success! Welcome {user_data['username']}")
        else:
            print(f"   Failed: {response.json()}")
            return
        print()
        
        # Step 3: Report a lost item
        print("3. Reporting lost item...")
        lost_item_data = {
            "name": "Lost Wallet",
            "description": "Black leather wallet with ID card",
            "category": "Wallet/Purse",
            "location": "Library",
            "date": "2023-10-15",
            "type": "LOST",
            "ownerId": user_id,
            "contactInfo": "testuser@srmist.edu.in"
        }
        response = requests.post(f"{BASE_URL}/items", json=lost_item_data)
        print(f"   Status: {response.status_code}")
        if response.status_code == 201:
            item_data = response.json()
            lost_item_id = item_data["id"]
            print(f"   Success! Lost item ID: {lost_item_id}")
        else:
            print(f"   Failed: {response.json()}")
        print()
        
        # Step 4: Report a found item (to create a match)
        print("4. Reporting found item...")
        found_item_data = {
            "name": "Lost Wallet",
            "description": "Black leather wallet found in library",
            "category": "Wallet/Purse",
            "location": "Library",
            "date": "2023-10-16",
            "type": "FOUND",
            "ownerId": user_id,
            "contactInfo": "testuser@srmist.edu.in"
        }
        response = requests.post(f"{BASE_URL}/items", json=found_item_data)
        print(f"   Status: {response.status_code}")
        if response.status_code == 201:
            item_data = response.json()
            found_item_id = item_data["id"]
            print(f"   Success! Found item ID: {found_item_id}")
        else:
            print(f"   Failed: {response.json()}")
        print()
        
        # Step 5: Search for items
        print("5. Searching for items...")
        search_params = {
            "category": "Wallet/Purse",
            "type": "LOST",
            "location": "Library"
        }
        response = requests.get(f"{BASE_URL}/items/search", params=search_params)
        print(f"   Status: {response.status_code}")
        if response.status_code == 200:
            items = response.json()
            print(f"   Success! Found {len(items)} items")
            for item in items:
                print(f"   - {item['name']} ({item['type']}) at {item['location']}")
        else:
            print(f"   Failed: {response.json()}")
        print()
        
        # Step 6: Check for matches
        print("6. Checking for matches...")
        response = requests.get(f"{BASE_URL}/items/matches/{user_id}")
        print(f"   Status: {response.status_code}")
        if response.status_code == 200:
            matches = response.json()
            print(f"   Success! Found {len(matches)} matches")
            for match in matches:
                print(f"   - {match['name']} ({match['type']}) reported by {match['contactInfo']}")
        else:
            print(f"   Failed: {response.json()}")
        print()
        
        print("Full workflow test completed successfully!")
        print("The frontend should now work with all features.")
        
    except requests.exceptions.ConnectionError:
        print("Error: Could not connect to the backend server.")
        print("Please make sure the FoundIt Backend server is running on port 7000.")
    except Exception as e:
        print(f"An error occurred: {e}")

if __name__ == "__main__":
    test_full_workflow()