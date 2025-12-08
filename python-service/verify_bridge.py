import requests
import json

try:
    print("Testing Python Bridge Server at localhost:5000...")
    response = requests.post('http://localhost:5000/analyze', json={'text': 'Hello World from Verifier'})
    if response.status_code == 200:
        print("✅ SUCCESS: Bridge returned:", response.json())
    else:
        print(f"❌ FAILED: Status {response.status_code}")
except Exception as e:
    print(f"❌ ERROR: Could not connect to Python Bridge: {e}")
