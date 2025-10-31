import requests
import json

BASE_URL = "http://localhost:7070"

def test_health_endpoint():
    print("Testing Health Endpoint...")
    response = requests.get(f"{BASE_URL}/health")
    print(f"Status Code: {response.status_code}")
    print(f"Response: {response.json()}")
    print()

def test_register_valid_user():
    print("Testing Register Endpoint with valid data...")
    data = {
        "username": "testuser",
        "email": "testuser@srmist.edu.in",
        "password": "password123"
    }
    response = requests.post(f"{BASE_URL}/auth/register", json=data)
    print(f"Status Code: {response.status_code}")
    print(f"Response: {response.json()}")
    print()

def test_register_invalid_email():
    print("Testing Register Endpoint with invalid email...")
    data = {
        "username": "testuser2",
        "email": "testuser2@gmail.com",
        "password": "password123"
    }
    response = requests.post(f"{BASE_URL}/auth/register", json=data)
    print(f"Status Code: {response.status_code}")
    print(f"Response: {response.json()}")
    print()

def test_register_duplicate_user():
    print("Testing Register Endpoint with duplicate user...")
    data = {
        "username": "testuser",
        "email": "testuser@srmist.edu.in",
        "password": "password123"
    }
    response = requests.post(f"{BASE_URL}/auth/register", json=data)
    print(f"Status Code: {response.status_code}")
    print(f"Response: {response.json()}")
    print()

def test_login_valid_credentials():
    print("Testing Login Endpoint with valid credentials...")
    data = {
        "email": "testuser@srmist.edu.in",
        "password": "password123"
    }
    response = requests.post(f"{BASE_URL}/auth/login", json=data)
    print(f"Status Code: {response.status_code}")
    print(f"Response: {response.json()}")
    print()

def test_login_invalid_credentials():
    print("Testing Login Endpoint with invalid credentials...")
    data = {
        "email": "testuser@srmist.edu.in",
        "password": "wrongpassword"
    }
    response = requests.post(f"{BASE_URL}/auth/login", json=data)
    print(f"Status Code: {response.status_code}")
    print(f"Response: {response.json()}")
    print()

def test_login_nonexistent_user():
    print("Testing Login Endpoint with nonexistent user...")
    data = {
        "email": "nonexistent@srmist.edu.in",
        "password": "password123"
    }
    response = requests.post(f"{BASE_URL}/auth/login", json=data)
    print(f"Status Code: {response.status_code}")
    print(f"Response: {response.json()}")
    print()

if __name__ == "__main__":
    print("Testing FoundIt Backend Authentication Endpoints")
    print("=" * 50)
    
    try:
        test_health_endpoint()
        test_register_valid_user()
        test_register_invalid_email()
        test_register_duplicate_user()
        test_login_valid_credentials()
        test_login_invalid_credentials()
        test_login_nonexistent_user()
        
        print("All tests completed!")
    except requests.exceptions.ConnectionError:
        print("Error: Could not connect to the server. Please make sure the FoundIt Backend server is running on port 7000.")
    except Exception as e:
        print(f"An error occurred: {e}")