import requests
import json
import base64
import time

def decode_jwt_payload(token):
    """Decode JWT payload to verify structure"""
    try:
        # Split the token into parts
        parts = token.split('.')
        if len(parts) != 3:
            return None
            
        # Decode the payload (second part)
        payload = parts[1]
        
        # Add padding if necessary
        padding = 4 - len(payload) % 4
        if padding != 4:
            payload += '=' * padding
            
        # Decode base64
        decoded_bytes = base64.urlsafe_b64decode(payload)
        decoded_payload = decoded_bytes.decode('utf-8')
        
        # Parse JSON
        return json.loads(decoded_payload)
    except Exception as e:
        print(f"Error decoding JWT: {e}")
        return None

def test_jwt():
    print("Testing JWT Token Decoding")
    print("=" * 30)
    
    # Use the latest timestamp from our test
    timestamp = int(time.time())
    
    # Register a test user
    register_data = {
        "username": f"jwttest{timestamp}",
        "email": f"jwttest{timestamp}@srmist.edu.in",
        "password": "password123"
    }
    
    response = requests.post("http://localhost:7070/auth/register", json=register_data)
    if response.status_code != 201:
        print(f"Registration failed: {response.json()}")
        return
        
    print(f"User registered successfully")
    
    # Login to get token
    login_data = {
        "email": f"jwttest{timestamp}@srmist.edu.in",
        "password": "password123"
    }
    
    response = requests.post("http://localhost:7070/auth/login", json=login_data)
    if response.status_code != 200:
        print(f"Login failed: {response.json()}")
        return
        
    login_response = response.json()
    token = login_response.get("token")
    
    print(f"Token received: {token[:50]}...")
    
    # Decode the token
    payload = decode_jwt_payload(token)
    if payload:
        print("Decoded payload:")
        for key, value in payload.items():
            print(f"  {key}: {value}")
    else:
        print("Failed to decode payload")

if __name__ == "__main__":
    test_jwt()