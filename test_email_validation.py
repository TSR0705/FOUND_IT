def test_college_email_validation():
    """Test the college email validation logic"""
    
    def validate_college_email(email):
        """Validate if email ends with @srmist.edu.in"""
        return email.endswith("@srmist.edu.in")
    
    print("Testing College Email Validation")
    print("=" * 40)
    
    # Test cases
    test_cases = [
        ("valid@srmist.edu.in", True, "Valid college email"),
        ("student@srmist.edu.in", True, "Valid student email"),
        ("faculty@srmist.edu.in", True, "Valid faculty email"),
        ("user@gmail.com", False, "Invalid domain"),
        ("test@yahoo.com", False, "Invalid domain"),
        ("user@srmist.edu", False, "Missing .in"),
        ("user@university.edu.in", False, "Wrong institution"),
        ("", False, "Empty email"),
        ("invalid@", False, "Incomplete email"),
    ]
    
    passed = 0
    failed = 0
    
    for email, expected, description in test_cases:
        result = validate_college_email(email)
        status = "PASS" if result == expected else "FAIL"
        
        if result == expected:
            passed += 1
        else:
            failed += 1
            
        print(f"{status}: {description}")
        print(f"  Email: '{email}'")
        print(f"  Expected: {expected}, Got: {result}")
        print()
    
    print(f"Results: {passed} passed, {failed} failed")
    
    if failed == 0:
        print("✅ All email validation tests passed!")
    else:
        print("❌ Some email validation tests failed!")

if __name__ == "__main__":
    test_college_email_validation()